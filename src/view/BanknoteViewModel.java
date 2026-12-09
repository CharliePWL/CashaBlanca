package view;

import javafx.beans.property.ObjectProperty;
import javafx.beans.property.SimpleObjectProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.beans.property.StringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import model.Banknote;
import model.BanknoteModel;
import model.Currency;

import java.util.ArrayList;

public class BanknoteViewModel
{
    private BanknoteModel modelManager;
    private ObservableList<Banknote> banknotes;
    private ObjectProperty<Banknote> selectedBanknote;
    private StringProperty errorMessage;
    private StringProperty statsText;
    private StringProperty conversionResult;

    private String searchQuery;
    private String conditionFilter;
    private boolean favoritesOnly;
    private String sortCriteria;

    public BanknoteViewModel(BanknoteModel modelManager)
    {
        this.modelManager = modelManager;
        this.banknotes = FXCollections.observableArrayList();
        this.selectedBanknote = new SimpleObjectProperty<>();
        this.errorMessage = new SimpleStringProperty("");
        this.statsText = new SimpleStringProperty("");
        this.conversionResult = new SimpleStringProperty("");

        this.searchQuery = "";
        this.conditionFilter = "All";
        this.favoritesOnly = false;
        this.sortCriteria = "None";

        loadAllBanknotes();
    }

    public ObservableList<Banknote> getBanknotes()
    {
        return banknotes;
    }

    public ObjectProperty<Banknote> selectedBanknoteProperty()
    {
        return selectedBanknote;
    }

    public StringProperty errorMessageProperty()
    {
        return errorMessage;
    }

    public StringProperty statsTextProperty()
    {
        return statsText;
    }

    public StringProperty conversionResultProperty()
    {
        return conversionResult;
    }

    public void loadAllBanknotes()
    {
        this.searchQuery = "";
        this.conditionFilter = "All";
        this.favoritesOnly = false;
        this.sortCriteria = "None";
        banknotes.setAll(modelManager.getAllBanknotes());
        updateStats();
    }

    public boolean addBanknote(Banknote banknote)
    {
        try
        {
            modelManager.addBanknote(banknote);
            errorMessage.set("");
            applyFilters();
            return true;
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
            return false;
        }
    }

    public boolean updateBanknote(Banknote oldBanknote, Banknote newBanknote)
    {
        try
        {
            modelManager.updateBanknote(oldBanknote, newBanknote);
            errorMessage.set("");
            applyFilters();
            return true;
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
            return false;
        }
    }

    public void removeSelectedBanknote()
    {
        Banknote selected = selectedBanknote.get();
        if (selected == null)
        {
            errorMessage.set("Please select a banknote first");
            return;
        }
        try
        {
            modelManager.removeBanknote(selected);
            selectedBanknote.set(null);
            errorMessage.set("");
            applyFilters();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
        }
    }

    public void toggleFavorite(Banknote banknote)
    {
        if (banknote == null)
        {
            errorMessage.set("Please select a banknote first");
            return;
        }
        try
        {
            modelManager.toggleFavorite(banknote);
            errorMessage.set("");
            applyFilters();
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
        }
    }

    public void searchBanknotes(String query)
    {
        if (query == null)
        {
            this.searchQuery = "";
        }
        else
        {
            this.searchQuery = query.trim();
        }
        applyFilters();
    }

    public void filterByCondition(String condition)
    {
        if (condition == null)
        {
            this.conditionFilter = "All";
        }
        else
        {
            this.conditionFilter = condition;
        }
        applyFilters();
    }

    public void filterFavoritesOnly(boolean favoritesOnly)
    {
        this.favoritesOnly = favoritesOnly;
        applyFilters();
    }

    public void sortBanknotes(String criteria)
    {
        if (criteria == null)
        {
            this.sortCriteria = "None";
        }
        else
        {
            this.sortCriteria = criteria;
        }
        applyFilters();
    }

    public void convertCurrency(double amount, Currency from, Currency to)
    {
        try
        {
            double converted = modelManager.convertCurrency(amount, from, to);
            errorMessage.set("");
            conversionResult.set(String.format("%.2f %s = %.2f %s",
                    amount, from.getCode(), converted, to.getCode()));
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
            conversionResult.set("");
        }
    }

    public boolean updateExchangeRate(Currency from, Currency to, double rate)
    {
        try
        {
            modelManager.updateExchangeRate(from, to, rate);
            errorMessage.set("");
            conversionResult.set("Rate updated.");
            return true;
        }
        catch (IllegalArgumentException | IllegalStateException e)
        {
            errorMessage.set(e.getMessage());
            return false;
        }
    }

    public ArrayList<Currency> getCurrencies()
    {
        return modelManager.getCurrencies();
    }

    public double getExchangeRate(Currency from, Currency to)
    {
        return modelManager.getExchangeRate(from, to);
    }

    private void applyFilters()
    {
        ArrayList<Banknote> list;
        if (sortCriteria != null && !sortCriteria.equals("None"))
        {
            list = modelManager.sortBanknotes(sortCriteria);
        }
        else
        {
            list = modelManager.getAllBanknotes();
        }

        String query = "";
        if (searchQuery != null)
        {
            query = searchQuery.trim().toLowerCase();
        }

        ArrayList<Banknote> filtered = new ArrayList<>();
        for (Banknote note : list)
        {
            if (favoritesOnly && !note.isFavorite())
            {
                continue;
            }
            if (conditionFilter != null && !conditionFilter.equals("All")
                    && !note.getCondition().equalsIgnoreCase(conditionFilter))
            {
                continue;
            }
            if (!query.isEmpty() && !matchesSearch(note, query))
            {
                continue;
            }
            filtered.add(note);
        }

        banknotes.setAll(filtered);
        updateStats();
    }

    private boolean matchesSearch(Banknote note, String query)
    {
        String text = note.getCountry().getName() + " "
                + note.getSerialNumber() + " "
                + note.getCurrency().toString() + " "
                + note.getDenomination().toString() + " "
                + note.getPrintDate().toString() + " "
                + note.getEstimatedValue();
        String textNoSpaces = text.toLowerCase().replace(" ", "");
        String queryNoSpaces = query.toLowerCase().replace(" ", "");
        return textNoSpaces.contains(queryNoSpaces);
    }

    private void updateStats()
    {
        statsText.set("Showing " + banknotes.size() + " of " + modelManager.getTotalBanknotes()
                + " | Countries: " + modelManager.getUniqueCountriesCount()
                + " | Total Value in USD: " + String.format("%.2f", modelManager.getTotalValue()));
    }
}
