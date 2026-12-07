package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.ArrayList;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BanknoteListTest
{
    private BanknoteList list;
    private Banknote spainFive;
    private Banknote japanThousand;
    private Banknote spainTwenty;

    private static Banknote banknote(String serial, String country, double denomination,
                                     int year, String condition, double value)
    {
        return new StandardBanknote(serial, value, condition, new Country(country, ""),
                new Denomination(denomination), new Date(year), new Currency("EUR", "E"));
    }

    @BeforeEach void setUp()
    {
        list = new BanknoteList();
        spainFive = banknote("S1", "Spain", 5, 2002, "Good", 30);
        japanThousand = banknote("J1", "Japan", 1000, 1984, "Very Good", 10);
        spainTwenty = banknote("S2", "Spain", 20, 1995, "Poor", 20);
        list.addBanknote(spainFive);
        list.addBanknote(japanThousand);
        list.addBanknote(spainTwenty);
    }

    @Test void addKeepsTheBanknotesInOrder()
    {
        assertEquals(3, list.getSize());
        assertSame(spainFive, list.getBanknote(0));
        assertSame(japanThousand, list.getBanknote(1));
        assertSame(spainTwenty, list.getBanknote(2));
    }

    @Test void addRejectsNullAndDuplicates()
    {
        assertThrows(IllegalArgumentException.class, () -> list.addBanknote(null));
        // same country (any case), denomination and serial
        assertThrows(IllegalArgumentException.class,
                () -> list.addBanknote(banknote("S1", "SPAIN", 5, 1990, "Poor", 1)));
        assertEquals(3, list.getSize());
    }

    @Test void isDuplicateChecksCountryDenominationAndSerial()
    {
        assertTrue(list.isDuplicate(" spain ", 5, " S1 "));
        assertEquals(false, list.isDuplicate("Spain", 10, "S1"));
        assertEquals(false, list.isDuplicate("Japan", 5, "S1"));
        assertEquals(false, list.isDuplicate("Spain", 5, "s1"));
    }

    @Test void removeTakesTheBanknoteOut()
    {
        list.removeBanknote(japanThousand);

        assertEquals(2, list.getSize());
        assertThrows(IllegalArgumentException.class, () -> list.removeBanknote(japanThousand));
    }

    @Test void getAllBanknotesReturnsACopy()
    {
        ArrayList<Banknote> all = list.getAllBanknotes();
        all.clear();

        assertEquals(3, list.getSize());
    }

    @Test void getFavoritesReturnsOnlyFavorites()
    {
        japanThousand.setFavorite(true);

        assertEquals(java.util.List.of(japanThousand), list.getFavorites());
    }

    @Test void getBanknotesByCountryIgnoresCase()
    {
        assertEquals(2, list.getBanknotesByCountry(" SPAIN ").size());
        assertEquals(3, list.getBanknotesByCountry("").size());
        assertEquals(0, list.getBanknotesByCountry("France").size());
    }

    @Test void searchLooksAtCountryAndSerial()
    {
        assertEquals(2, list.searchBanknotes("spa").size());
        assertEquals(java.util.List.of(japanThousand), list.searchBanknotes("j1"));
        assertEquals(3, list.searchBanknotes(null).size());
        assertEquals(0, list.searchBanknotes("nothing").size());
    }

    @Test void filterByConditionIgnoresCase()
    {
        assertEquals(java.util.List.of(japanThousand), list.filterByCondition("very good"));
        assertEquals(3, list.filterByCondition(" ").size());
    }

    @Test void sortsByEachCriteria()
    {
        assertEquals(java.util.List.of(japanThousand, spainFive, spainTwenty),
                list.sortBanknotes("Country"));
        assertEquals(java.util.List.of(spainFive, spainTwenty, japanThousand),
                list.sortBanknotes("denomination"));
        assertEquals(java.util.List.of(japanThousand, spainTwenty, spainFive),
                list.sortBanknotes("Year"));
        assertEquals(java.util.List.of(japanThousand, spainTwenty, spainFive),
                list.sortBanknotes("Estimated Value"));
        // sorting gives a new list and leaves the original order alone
        assertSame(spainFive, list.getBanknote(0));
    }

    @Test void sortRejectsUnknownCriteria()
    {
        assertThrows(IllegalArgumentException.class, () -> list.sortBanknotes("colour"));
        assertThrows(IllegalArgumentException.class, () -> list.sortBanknotes(null));
    }

    @Test void totalsAndUniqueCountries()
    {
        assertEquals(60, list.getTotalEstimatedValue());
        assertEquals(2, list.getUniqueCountriesCount());
        assertEquals(0, new BanknoteList().getTotalEstimatedValue());
    }
}
