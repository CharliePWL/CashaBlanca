package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

/** Tests Banknote through its two subclasses, StandardBanknote and SpecialBanknote. */
class BanknoteTest
{
    private Country spain;
    private Currency eur;
    private Denomination five;
    private Date year2000;

    @BeforeEach void setUp()
    {
        spain = new Country("Spain", "ES");
        eur = new Currency("EUR", "E");
        five = new Denomination(5);
        year2000 = new Date(2000);
    }

    private StandardBanknote standard(String serial)
    {
        return new StandardBanknote(serial, 10, "Good", spain, five, year2000, eur);
    }

    @Test void keepsTheGivenData()
    {
        StandardBanknote banknote = new StandardBanknote("  AB1  ", 10.5, " Fine ", spain,
                five, year2000, eur);

        assertEquals("AB1", banknote.getSerialNumber());
        assertEquals(10.5, banknote.getEstimatedValue());
        assertEquals("Fine", banknote.getCondition());
        assertEquals(spain, banknote.getCountry());
        assertEquals(five, banknote.getDenomination());
        assertEquals(2000, banknote.getPrintDate().getYear());
        assertEquals(eur, banknote.getCurrency());
        assertFalse(banknote.isFavorite());
    }

    @Test void rejectsInvalidData()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote(" ", 10, "Good", spain, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote(null, 10, "Good", spain, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", -1, "Good", spain, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", Double.NaN, "Good", spain, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", 10, "", spain, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", 10, "Good", null, five, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", 10, "Good", spain, null, year2000, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", 10, "Good", spain, five, null, eur));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A", 10, "Good", spain, five, year2000, null));
    }

    @Test void acceptsAnEstimatedValueOfZero()
    {
        StandardBanknote banknote = new StandardBanknote("A", 0, "Good", spain, five, year2000, eur);

        assertEquals(0, banknote.getEstimatedValue());
    }

    @Test void printDateCannotBeChangedFromOutside()
    {
        StandardBanknote banknote = standard("A");

        banknote.getPrintDate().setYear(1990);
        year2000.setYear(1980);

        assertEquals(2000, banknote.getPrintDate().getYear());
        assertNotSame(banknote.getPrintDate(), banknote.getPrintDate());
    }

    @Test void favoriteCanBeSetAndCleared()
    {
        StandardBanknote banknote = standard("A");

        banknote.setFavorite(true);
        assertTrue(banknote.isFavorite());
        banknote.setFavorite(false);
        assertFalse(banknote.isFavorite());
    }

    @Test void equalWhenSerialCountryAndDenominationMatch()
    {
        StandardBanknote a = standard("A1");
        SpecialBanknote b = new SpecialBanknote("A1", 99, "Poor", new Country("SPAIN", ""),
                new Denomination(5), new Date(1990), new Currency("USD", "$"), "sig", "note");

        assertEquals(a, b);
        assertEquals(a.hashCode(), b.hashCode());
        assertNotEquals(a, standard("A2"));
        assertNotEquals(a, new StandardBanknote("A1", 10, "Good", spain, new Denomination(10),
                year2000, eur));
        assertNotEquals(a, "A1");
    }

    @Test void specialBanknoteKeepsSignatureAndNote()
    {
        SpecialBanknote banknote = new SpecialBanknote("A", 10, "Good", spain, five, year2000,
                eur, "  Signed  ", "  My note ");

        assertEquals("Signed", banknote.getPrintSignature());
        assertEquals("My note", banknote.getPersonalNote());
    }

    @Test void specialBanknoteTurnsNullIntoEmptyText()
    {
        SpecialBanknote banknote = new SpecialBanknote("A", 10, "Good", spain, five, year2000,
                eur, null, null);

        assertEquals("", banknote.getPrintSignature());
        assertEquals("", banknote.getPersonalNote());
        assertTrue(banknote.toString().contains("Signature: None"));
    }

    @Test void toStringShowsTheMainData()
    {
        String text = standard("XY9").toString();

        assertTrue(text.contains("Spain"));
        assertTrue(text.contains("EUR"));
        assertTrue(text.contains("2000"));
        assertTrue(text.contains("XY9"));
    }
}
