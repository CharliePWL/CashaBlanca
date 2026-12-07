package model;

import org.junit.jupiter.api.Test;

import java.time.Year;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNotEquals;
import static org.junit.jupiter.api.Assertions.assertNotSame;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Tests for the small model classes: Country, Currency, Date, Denomination and ExchangeRate. */
class ValueClassesTest
{
    // ---------------------------------------------------------------- Country

    @Test void countryTrimsNameAndUppercasesIsoCode()
    {
        Country country = new Country("  Spain ", " es ");

        assertEquals("Spain", country.getName());
        assertEquals("ES", country.getIsoCode());
        assertEquals("Spain (ES)", country.toString());
    }

    @Test void countryWithoutIsoCode()
    {
        Country country = new Country("Atlantis", null);

        assertEquals("", country.getIsoCode());
        assertEquals("Atlantis", country.toString());
    }

    @Test void countryNeedsAName()
    {
        assertThrows(IllegalArgumentException.class, () -> new Country(" ", "ES"));
        assertThrows(IllegalArgumentException.class, () -> new Country(null, "ES"));
    }

    @Test void countriesAreEqualByNameIgnoringCase()
    {
        assertEquals(new Country("Spain", "ES"), new Country("SPAIN", ""));
        assertEquals(new Country("Spain", "ES").hashCode(), new Country("spain", "").hashCode());
        assertNotEquals(new Country("Spain", "ES"), new Country("France", "ES"));
    }

    // --------------------------------------------------------------- Currency

    @Test void currencyUppercasesCode()
    {
        Currency currency = new Currency(" eur ", " E ");

        assertEquals("EUR", currency.getCode());
        assertEquals("E", currency.getSymbol());
        assertEquals("EUR (E)", currency.toString());
    }

    @Test void currencyNeedsCodeAndSymbol()
    {
        assertThrows(IllegalArgumentException.class, () -> new Currency("", "E"));
        assertThrows(IllegalArgumentException.class, () -> new Currency("EUR", null));
    }

    @Test void currenciesAreEqualByCodeAndSymbol()
    {
        assertEquals(new Currency("EUR", "E"), new Currency("eur", "E"));
        assertEquals(new Currency("EUR", "E").hashCode(), new Currency("eur", "E").hashCode());
        assertNotEquals(new Currency("EUR", "E"), new Currency("EUR", "e"));
        assertNotEquals(new Currency("EUR", "E"), new Currency("USD", "E"));
    }

    // ------------------------------------------------------------------- Date

    @Test void dateAcceptsYearsUpToNow()
    {
        int currentYear = Year.now().getValue();

        assertEquals(1, new Date(1).getYear());
        assertEquals(currentYear, new Date(currentYear).getYear());
        assertEquals("1999", new Date(1999).toString());
    }

    @Test void dateRejectsYearsOutOfRange()
    {
        int nextYear = Year.now().getValue() + 1;

        assertThrows(IllegalArgumentException.class, () -> new Date(0));
        assertThrows(IllegalArgumentException.class, () -> new Date(nextYear));
    }

    @Test void dateCopyIsIndependent()
    {
        Date original = new Date(2000);
        Date copy = original.copy();

        copy.setYear(1990);

        assertNotSame(original, copy);
        assertEquals(2000, original.getYear());
    }

    // ----------------------------------------------------------- Denomination

    @Test void denominationMustBeAPositiveNumber()
    {
        assertThrows(IllegalArgumentException.class, () -> new Denomination(0));
        assertThrows(IllegalArgumentException.class, () -> new Denomination(-5));
        assertThrows(IllegalArgumentException.class, () -> new Denomination(Double.NaN));
        assertThrows(IllegalArgumentException.class,
                () -> new Denomination(Double.POSITIVE_INFINITY));
    }

    @Test void denominationToStringHidesUselessDecimals()
    {
        assertEquals("5", new Denomination(5).toString());
        assertEquals("0.5", new Denomination(0.5).toString());
    }

    @Test void denominationsAreEqualByValue()
    {
        assertEquals(new Denomination(5), new Denomination(5.0));
        assertEquals(new Denomination(5).hashCode(), new Denomination(5.0).hashCode());
        assertNotEquals(new Denomination(5), new Denomination(10));
    }

    // ----------------------------------------------------------- ExchangeRate

    @Test void exchangeRateKeepsItsData()
    {
        Currency eur = new Currency("EUR", "E");
        Currency usd = new Currency("USD", "$");
        ExchangeRate rate = new ExchangeRate(eur, usd, 1.08);

        assertEquals(eur, rate.getFromCurrency());
        assertEquals(usd, rate.getToCurrency());
        assertEquals(1.08, rate.getRate());

        rate.setRate(1.1);
        rate.setFromCurrency(usd);
        rate.setToCurrency(eur);

        assertEquals(1.1, rate.getRate());
        assertEquals(usd, rate.getFromCurrency());
        assertEquals(eur, rate.getToCurrency());
        assertEquals("1 USD ($) = 1.1 EUR (E)", rate.toString());
    }
}
