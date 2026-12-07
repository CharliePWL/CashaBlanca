package model;

import java.util.ArrayList;

public interface BanknoteModelManager
{
    void addBanknote(Banknote banknote);
    void removeBanknote(Banknote banknote);
    void updateBanknote(Banknote oldBanknote, Banknote newBanknote);
    void toggleFavorite(Banknote banknote);
    ArrayList<Banknote> getAllBanknotes();
    ArrayList<Banknote> searchBanknotes(String query);
    ArrayList<Banknote> getFavorites();
    ArrayList<Banknote> filterByCondition(String condition);
    ArrayList<Banknote> sortBanknotes(String criteria);
    int getTotalBanknotes();
    double getTotalValue();
    int getUniqueCountriesCount();
    ArrayList<Currency> getCurrencies();
    double getExchangeRate(Currency from, Currency to);
    double convertCurrency(double amount, Currency from, Currency to);
    void updateExchangeRate(Currency from, Currency to, double rate);
}
