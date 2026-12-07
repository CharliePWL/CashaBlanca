package model;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashSet;

public class BanknoteList implements Serializable
{
    private static final long serialVersionUID = 1L;

    private ArrayList<Banknote> banknotes;

    public BanknoteList()
    {
        this.banknotes = new ArrayList<>();
    }

    public void addBanknote(Banknote banknote)
    {
        if (banknote == null)
        {
            throw new IllegalArgumentException("Invalid data: banknote is required");
        }
        if (isDuplicate(banknote.getCountry().getName(),
                banknote.getDenomination().getValue(), banknote.getSerialNumber()))
        {
            throw new IllegalArgumentException("The same banknote cannot be added twice");
        }
        banknotes.add(banknote);
    }

    public void removeBanknote(Banknote banknote)
    {
        if (!banknotes.remove(banknote))
        {
            throw new IllegalArgumentException("Banknote not found in the collection");
        }
    }

    public Banknote getBanknote(int index)
    {
        return banknotes.get(index);
    }

    public ArrayList<Banknote> getAllBanknotes()
    {
        return new ArrayList<>(banknotes);
    }

    public ArrayList<Banknote> getFavorites()
    {
        ArrayList<Banknote> result = new ArrayList<>();
        for (Banknote banknote : banknotes)
        {
            if (banknote.isFavorite())
            {
                result.add(banknote);
            }
        }
        return result;
    }

    public ArrayList<Banknote> getBanknotesByCountry(String country)
    {
        if (country == null || country.trim().isEmpty())
        {
            return getAllBanknotes();
        }
        ArrayList<Banknote> result = new ArrayList<>();
        for (Banknote banknote : banknotes)
        {
            if (banknote.getCountry().getName().equalsIgnoreCase(country.trim()))
            {
                result.add(banknote);
            }
        }
        return result;
    }

    public boolean isDuplicate(String country, double denom, String serial)
    {
        for (Banknote banknote : banknotes)
        {
            if (banknote.getCountry().getName().equalsIgnoreCase(country.trim()) && Double.compare(banknote.getDenomination().getValue(), denom) == 0 && banknote.getSerialNumber().equals(serial.trim()))
            {
                return true;
            }
        }
        return false;
    }

    public ArrayList<Banknote> searchBanknotes(String query)
    {
        String text = (query == null) ? "" : query.trim().toLowerCase();
        ArrayList<Banknote> result = new ArrayList<>();
        for (Banknote banknote : banknotes)
        {
            if (banknote.getCountry().getName().toLowerCase().contains(text)
                    || banknote.getSerialNumber().toLowerCase().contains(text))
            {
                result.add(banknote);
            }
        }
        return result;
    }

    /** Banknotes with the given condition, ignoring upper and lower case. */
    public ArrayList<Banknote> filterByCondition(String condition)
    {
        if (condition == null || condition.trim().isEmpty())
        {
            return getAllBanknotes();
        }
        ArrayList<Banknote> result = new ArrayList<>();
        for (Banknote banknote : banknotes)
        {
            if (banknote.getCondition().equalsIgnoreCase(condition.trim()))
            {
                result.add(banknote);
            }
        }
        return result;
    }


    public ArrayList<Banknote> sortBanknotes(String criteria)
    {
        ArrayList<Banknote> result = new ArrayList<>(banknotes);
        String key = (criteria == null) ? "" : criteria.trim().toLowerCase();
        switch (key)
        {
            case "country":
                result.sort(Comparator.comparing(
                        (Banknote b) -> b.getCountry().getName().toLowerCase()));
                break;
            case "denomination":
                result.sort(Comparator.comparingDouble(
                        (Banknote b) -> b.getDenomination().getValue()));
                break;
            case "year":
            case "print year":
                result.sort(Comparator.comparingInt(
                        (Banknote b) -> b.getPrintDate().getYear()));
                break;
            case "value":
            case "estimated value":
                result.sort(Comparator.comparingDouble(Banknote::getEstimatedValue));
                break;
            default:
                throw new IllegalArgumentException("Unknown sort criteria: " + criteria);
        }
        return result;
    }

    public double getTotalEstimatedValue()
    {
        double total = 0;
        for (Banknote banknote : banknotes)
        {
            total += banknote.getEstimatedValue();
        }
        return total;
    }

    public int getUniqueCountriesCount()
    {
        HashSet<String> countries = new HashSet<>();
        for (Banknote banknote : banknotes)
        {
            countries.add(banknote.getCountry().getName().toLowerCase());
        }
        return countries.size();
    }

    public int getSize()
    {
        return banknotes.size();
    }
}
