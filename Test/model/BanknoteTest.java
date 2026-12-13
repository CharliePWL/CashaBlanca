package model;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

public class BanknoteTest
{
    @Test public void constructorStoresValues()
    {
        Banknote note = new StandardBanknote("A123", 50.0, "Fine",
                new Country("Denmark", "DK"), new Denomination(100), new Date(1999),
                new Currency("DKK", "kr"));
        assertEquals("A123", note.getSerialNumber());
        assertEquals(50.0, note.getEstimatedValue());
        assertEquals(1999, note.getPrintDate().getYear());
        assertFalse(note.isFavorite());
    }

    @Test public void invalidValuesThrow()
    {
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("", 50.0, "Fine", new Country("Denmark", "DK"),
                        new Denomination(100), new Date(1999), new Currency("DKK", "kr")));
        assertThrows(IllegalArgumentException.class,
                () -> new StandardBanknote("A123", -1.0, "Fine",
                        new Country("Denmark", "DK"), new Denomination(100), new Date(1999),
                        new Currency("DKK", "kr")));
    }

    @Test public void specialBanknoteStoresSignatureAndNote()
    {
        SpecialBanknote note = new SpecialBanknote("S1", 200.0, "Good",
                new Country("Spain", "ES"), new Denomination(5), new Date(2002),
                new Currency("EUR", "€"), "Governor", "Gift");
        assertEquals("Governor", note.getPrintSignature());
        assertEquals("Gift", note.getPersonalNote());
    }
}
