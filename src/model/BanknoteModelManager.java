package model;

import utils.MyFileHandler;

import java.io.FileNotFoundException;
import java.io.IOException;
import java.util.ArrayList;

public class BanknoteModelManager implements BanknoteModel
{
    private static final String BANKNOTES_FILE = "banknotes.json";
    private static final String RATES_FILE = "rates.json";

    private BanknoteList banknoteList;
    private ArrayList<ExchangeRate> exchangeRates;
    private ArrayList<Currency> currencies;
    private final MyFileHandler fileHandler;

    public BanknoteModelManager(MyFileHandler fileHandler)
    {
        this.fileHandler = fileHandler;
        this.banknoteList = new BanknoteList();
        createCurrencies();
        createDefaultRates();
        loadData();
    }

    // ---------------------------------------------------------------- banknotes

    @Override public void addBanknote(Banknote banknote)
    {
        banknoteList.addBanknote(banknote);
        try
        {
            saveData();
        }
        catch (IllegalStateException e)
        {
            banknoteList.removeBanknote(banknote);
            throw e;
        }
    }

    @Override public void removeBanknote(Banknote banknote)
    {
        banknoteList.removeBanknote(banknote);
        try
        {
            saveData();
        }
        catch (IllegalStateException e)
        {
            banknoteList.addBanknote(banknote);
            throw e;
        }
    }

    @Override public void updateBanknote(Banknote oldBanknote, Banknote newBanknote)
    {
        if (oldBanknote == null || newBanknote == null)
        {
            throw new IllegalArgumentException("Invalid data: banknote is required");
        }
        banknoteList.removeBanknote(oldBanknote);
        try
        {
            banknoteList.addBanknote(newBanknote);
        }
        catch (IllegalArgumentException e)
        {
            banknoteList.addBanknote(oldBanknote);
            throw e;
        }
        newBanknote.setFavorite(oldBanknote.isFavorite());
        try
        {
            saveData();
        }
        catch (IllegalStateException e)
        {
            banknoteList.removeBanknote(newBanknote);
            banknoteList.addBanknote(oldBanknote);
            throw e;
        }
    }

    @Override public void toggleFavorite(Banknote banknote)
    {
        if (banknote == null)
        {
            throw new IllegalArgumentException("Invalid data: banknote is required");
        }
        banknote.setFavorite(!banknote.isFavorite());
        try
        {
            saveData();
        }
        catch (IllegalStateException e)
        {
            banknote.setFavorite(!banknote.isFavorite());
            throw e;
        }
    }

    @Override public ArrayList<Banknote> getAllBanknotes()
    {
        return banknoteList.getAllBanknotes();
    }

    @Override public ArrayList<Banknote> searchBanknotes(String query)
    {
        return banknoteList.searchBanknotes(query);
    }

    @Override public ArrayList<Banknote> getFavorites()
    {
        return banknoteList.getFavorites();
    }

    @Override public ArrayList<Banknote> filterByCondition(String condition)
    {
        return banknoteList.filterByCondition(condition);
    }

    @Override public ArrayList<Banknote> sortBanknotes(String criteria)
    {
        return banknoteList.sortBanknotes(criteria);
    }

    @Override public int getTotalBanknotes()
    {
        return banknoteList.getSize();
    }

    @Override public double getTotalValue()
    {
        return banknoteList.getTotalEstimatedValue();
    }

    @Override public int getUniqueCountriesCount()
    {
        return banknoteList.getUniqueCountriesCount();
    }

    // --------------------------------------------------------------- currencies

    @Override public ArrayList<Currency> getCurrencies()
    {
        return new ArrayList<>(currencies);
    }

    @Override public double getExchangeRate(Currency from, Currency to)
    {
        checkCurrencies(from, to);
        if (from.getCode().equals(to.getCode()))
        {
            return 1.0;
        }
        return findRate(from, to).getRate();
    }

    @Override public double convertCurrency(double amount, Currency from,
                                            Currency to)
    {
        if (Double.isNaN(amount) || Double.isInfinite(amount) || amount <= 0)
        {
            throw new IllegalArgumentException(
                    "Invalid data: amount must be a number above 0");
        }
        return amount * getExchangeRate(from, to);
    }

    @Override public void updateExchangeRate(Currency from, Currency to,
                                             double rate)
    {
        checkCurrencies(from, to);
        if (from.getCode().equals(to.getCode()))
        {
            throw new IllegalArgumentException(
                    "Invalid data: choose two different currencies");
        }
        if (Double.isNaN(rate) || Double.isInfinite(rate) || rate <= 0)
        {
            throw new IllegalArgumentException(
                    "Invalid data: rate must be a number above 0");
        }
        ExchangeRate forward = findRate(from, to);
        ExchangeRate backward = findRate(to, from);
        double oldForward = forward.getRate();
        double oldBackward = backward.getRate();
        forward.setRate(rate);
        backward.setRate(1.0 / rate);
        try
        {
            saveData();
        }
        catch (IllegalStateException e)
        {
            forward.setRate(oldForward);
            backward.setRate(oldBackward);
            throw e;
        }
    }

    // ------------------------------------------------------------------ helpers

    private void checkCurrencies(Currency from, Currency to)
    {
        if (from == null || to == null)
        {
            throw new IllegalArgumentException("Invalid data: currency is required");
        }
    }

    private ExchangeRate findRate(Currency from, Currency to)
    {
        for (ExchangeRate exchangeRate : exchangeRates)
        {
            if (exchangeRate.getFromCurrency().getCode().equals(from.getCode())
                    && exchangeRate.getToCurrency().getCode().equals(to.getCode()))
            {
                return exchangeRate;
            }
        }
        throw new IllegalArgumentException("No exchange rate stored for "
                + from.getCode() + " to " + to.getCode());
    }

    private void createCurrencies()
    {
        currencies = new ArrayList<>();
        currencies.add(new Currency("EUR", "\u20AC"));
        currencies.add(new Currency("USD", "$"));
        currencies.add(new Currency("DKK", "kr"));
        currencies.add(new Currency("GBP", "\u00A3"));
        currencies.add(new Currency("JPY", "\u00A5"));
    }

    private void createDefaultRates()
    {
        // Amount of each currency worth 1 EUR: EUR, USD, DKK, GBP, JPY
        double[] perEuro = {1.0, 1.08, 7.46, 0.86, 163.0};
        exchangeRates = new ArrayList<>();
        for (int i = 0; i < currencies.size(); i++)
        {
            for (int j = 0; j < currencies.size(); j++)
            {
                if (i != j)
                {
                    exchangeRates.add(new ExchangeRate(currencies.get(i),
                            currencies.get(j), perEuro[j] / perEuro[i]));
                }
            }
        }
    }

    // -------------------------------------------------------------- persistence

    @SuppressWarnings("unchecked") private void loadData()
    {
        try
        {
            banknoteList = (BanknoteList) fileHandler.readFromBinaryFile(
                    BANKNOTES_FILE);
        }
        catch (FileNotFoundException e)
        {
            // first run: no file yet, keep the empty list
        }
        catch (IOException | ClassNotFoundException | ClassCastException e)
        {
            System.err.println("Could not load banknotes: " + e.getMessage());
        }

        try
        {
            exchangeRates = (ArrayList<ExchangeRate>) fileHandler.readFromBinaryFile(
                    RATES_FILE);
        }
        catch (FileNotFoundException e)
        {
            // first run: no file yet, keep the preset rates
        }
        catch (IOException | ClassNotFoundException | ClassCastException e)
        {
            System.err.println("Could not load exchange rates: " + e.getMessage());
        }
    }

    private void saveData()
    {
        try
        {
            fileHandler.writeToBinaryFile(BANKNOTES_FILE, banknoteList);
            fileHandler.writeToBinaryFile(RATES_FILE, exchangeRates);
        }
        catch (IOException e)
        {
            throw new IllegalStateException("Could not save data: " + e.getMessage());
        }
    }
}
