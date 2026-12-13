package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BanknoteListTest
{
    private BanknoteList list;
    private Banknote danish;
    private Banknote spanish;

    @BeforeEach public void setUp()
    {
        list = new BanknoteList();
        danish = new StandardBanknote("DK1", 50.0, "Fine",
                new Country("Denmark", "DK"), new Denomination(100), new Date(1999),
                new Currency("DKK", "kr"));
        spanish = new StandardBanknote("ES1", 120.0, "Good",
                new Country("Spain", "ES"), new Denomination(5), new Date(2002),
                new Currency("EUR", "€"));
        list.addBanknote(danish);
        list.addBanknote(spanish);
    }

    @Test public void addAndRemove()
    {
        assertEquals(2, list.getSize());
        list.removeBanknote(danish);
        assertEquals(1, list.getSize());
    }

    @Test public void addingDuplicateThrows()
    {
        Banknote copy = new StandardBanknote("DK1", 1.0, "Good",
                new Country("Denmark", "DK"), new Denomination(100), new Date(2010),
                new Currency("DKK", "kr"));
        assertThrows(IllegalArgumentException.class, () -> list.addBanknote(copy));
    }

    @Test public void searchAndFilter()
    {
        assertEquals(1, list.searchBanknotes("spa").size());
        assertEquals(1, list.filterByCondition("Fine").size());
    }

    @Test public void sortByCountry()
    {
        assertEquals("Denmark",
                list.sortBanknotes("Country").get(0).getCountry().getName());
    }

    @Test public void totals()
    {
        assertEquals(170.0, list.getTotalEstimatedValue(), 0.0001);
        assertEquals(2, list.getUniqueCountriesCount());
    }
}
