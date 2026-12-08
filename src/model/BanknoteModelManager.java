package model;

import utils.MyFileHandler;

import java.io.IOException;
import java.util.ArrayList;

public class BanknoteModelManager implements BanknoteModel
{
    private final String RATES_FILE = "rates.bin";
    private final String BANKNOTES_FILE = "banknotes.bin";

    private BanknoteList banknoteList;
    private ArrayList<ExchangeRate> exchangeRates;
    private ArrayList<Currency> currencies;
    private MyFileHandler fileHandler;

    public BanknoteModelManager(MyFileHandler fileHandler)
    {
        this.fileHandler = fileHandler;
        createCurrencies();
        loadData();
    }

    @Override public void addBanknote(Banknote banknote)
    {
        banknoteList.addBanknote(banknote);
        saveData();
    }

    @Override public void removeBanknote(Banknote banknote)
    {
        banknoteList.removeBanknote(banknote);
        saveData();
    }

    @Override public void updateBanknote(Banknote oldBanknote,
                                         Banknote newBanknote)
    {
        banknoteList.removeBanknote(oldBanknote);
        try
        {
            newBanknote.setFavorite(oldBanknote.isFavorite());
            banknoteList.addBanknote(newBanknote);
        }
        catch (IllegalStateException e)
        {
            banknoteList.addBanknote(oldBanknote);
            throw e;
        }
        saveData();
    }

    @Override public void toggleFavorite(Banknote banknote)
    {
        banknote.setFavorite(!banknote.isFavorite());
        saveData();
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

    @Override public ArrayList<Currency> getCurrencies()
    {
        return new ArrayList<>(currencies);
    }

    @Override public double getExchangeRate(Currency from, Currency to)
    {
        checkCurrencies(from, to);
        if (from.equals(to))
        {
            return 1.0;
        }
        ExchangeRate rate = findRate(from, to);
        if (rate == null)
        {
            throw new IllegalStateException(
                    "No exchange rate from " + from.getCode() + " to " + to.getCode());
        }
        return rate.getRate();
    }

    @Override public double convertCurrency(double amount, Currency from,
                                            Currency to)
    {
        return amount * getExchangeRate(from, to);
    }

    @Override public void updateExchangeRate(Currency from, Currency to,
                                             double rate)
    {
        checkCurrencies(from, to);
        ExchangeRate existing = findRate(from, to);
        if (existing == null)
        {
            exchangeRates.add(new ExchangeRate(from, to, rate));
        }
        else
        {
            existing.setRate(rate);
        }
        saveData();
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
            System.out.println("Could not save data: " + e.getMessage());
        }
    }

    @SuppressWarnings("unchecked")
    private void loadData()
    {
        try
        {
            banknoteList = (BanknoteList) fileHandler.readFromBinaryFile(
                    BANKNOTES_FILE);
        }
        catch (IOException | ClassNotFoundException e)
        {
            banknoteList = new BanknoteList();
        }
        try
        {
            exchangeRates = (ArrayList<ExchangeRate>) fileHandler.readFromBinaryFile(
                    RATES_FILE);
        }
        catch (IOException | ClassNotFoundException e)
        {
            createDefaultRates();
        }
    }

    private void createCurrencies()
    {
        currencies = new ArrayList<>();
        currencies.add(new Currency("EUR", "€"));
        currencies.add(new Currency("USD", "$"));
        currencies.add(new Currency("DKK", "kr"));
        currencies.add(new Currency("GBP", "£"));
    }

    private void createDefaultRates()
    {
        exchangeRates = new ArrayList<>();
        double[] valueInEur = {1.0, 0.92, 0.134, 1.17};
        for (int i = 0; i < currencies.size(); i++)
        {
            for (int j = 0; j < currencies.size(); j++)
            {
                if (i != j)
                {
                    double rate = Math.round(valueInEur[i] / valueInEur[j] * 10000)
                            / 10000.0;
                    exchangeRates.add(
                            new ExchangeRate(currencies.get(i), currencies.get(j), rate));
                }
            }
        }
    }

    private void checkCurrencies(Currency from, Currency to)
    {
        if (from == null || to == null)
        {
            throw new IllegalArgumentException("Choose both currencies");
        }
    }

    private ExchangeRate findRate(Currency from, Currency to)
    {
        for (ExchangeRate rate : exchangeRates)
        {
            if (rate.getFromCurrency().equals(from) && rate.getToCurrency()
                    .equals(to))
            {
                return rate;
            }
        }
        return null;
    }
}
