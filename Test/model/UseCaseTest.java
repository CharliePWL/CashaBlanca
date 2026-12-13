package model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.MyFileHandler;

import java.io.File;
import java.time.Year;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Use-case tests for section 4.3 (UC1-UC4).
 * UC1 Add banknote, UC2 Manage collection, UC3 Edit/remove banknote,
 * UC4 Convert currency and update exchange rate.
 */
public class UseCaseTest
{
    // The model saves to these files. They are moved away during each test
    // and put back afterward, so the tests never touch your real collection.
    private static final String[] DATA_FILES = {"banknotes.bin", "rates.bin"};

    private BanknoteModel model;
    private Currency eur;
    private Currency dkk;
    private Country denmark;
    private Country spain;

    @BeforeEach public void setUp()
    {
        for (String fileName : DATA_FILES)
        {
            File backup = new File(fileName + ".testbackup");
            backup.delete();
            new File(fileName).renameTo(backup);
        }
        model = new BanknoteModelManager(new MyFileHandler());
        eur = model.getCurrencies().get(0);
        dkk = model.getCurrencies().get(2);
        denmark = new Country("Denmark", "DK");
        spain = new Country("Spain", "ES");
    }

    @AfterEach public void tearDown()
    {
        for (String fileName : DATA_FILES)
        {
            File file = new File(fileName);
            file.delete();
            new File(fileName + ".testbackup").renameTo(file);
        }
    }

    private Banknote danishNote(String serial, double value)
    {
        return new StandardBanknote(serial, value, "Fine", denmark,
                new Denomination(100), new Date(1999), dkk);
    }

    // ------------------------------------------------------------ UC1: add

    @Test public void uc1_addValidBanknote()
    {
        model.addBanknote(danishNote("DK1", 50.0));
        assertEquals(1, model.getTotalBanknotes());
        assertEquals(50.0, model.getTotalValue(), 0.0001);
    }

    @Test public void uc1_duplicateSerialIsRejected()
    {
        model.addBanknote(danishNote("DK1", 50.0));
        assertThrows(IllegalArgumentException.class,
                () -> model.addBanknote(danishNote("DK1", 10.0)));
        assertEquals(1, model.getTotalBanknotes());
    }

    @Test public void uc1_duplicateWithSpacesAndOtherCaseIsRejected()
    {
        model.addBanknote(danishNote("DK1", 50.0));
        Banknote copy = new StandardBanknote(" DK1 ", 10.0, "Good",
                new Country("  denmark ", "DK"), new Denomination(100), new Date(2005),
                dkk);
        assertThrows(IllegalArgumentException.class, () -> model.addBanknote(copy));
        assertEquals(1, model.getTotalBanknotes());
    }

    @Test public void uc1_sameSerialInOtherCountryIsAccepted()
    {
        model.addBanknote(danishNote("X1", 50.0));
        model.addBanknote(new StandardBanknote("X1", 20.0, "Fine", spain,
                new Denomination(100), new Date(2002), eur));
        assertEquals(2, model.getTotalBanknotes());
    }

    @Test public void uc1_invalidDenominationIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> new Denomination(0));
        assertThrows(IllegalArgumentException.class, () -> new Denomination(-20));
    }

    @Test public void uc1_notANumberEstimatedValueIsRejected()
    {
        assertThrows(IllegalArgumentException.class, () -> danishNote("DK1", Double.NaN));
        assertEquals(0, model.getTotalBanknotes());
    }

    @Test public void uc1_invalidPrintYearIsRejected()
    {
        int nextYear = Year.now().getValue() + 1;
        assertThrows(IllegalArgumentException.class, () -> new Date(0));
        assertThrows(IllegalArgumentException.class, () -> new Date(nextYear));
    }

    // -------------------------------------------------- UC2: manage collection

    @Test public void uc2_sortByEstimatedValue()
    {
        model.addBanknote(danishNote("DK1", 80.0));
        model.addBanknote(danishNote("DK2", 15.0));
        assertEquals("DK2", model.sortBanknotes("Value").get(0).getSerialNumber());
    }

    @Test public void uc2_unknownSortCriteriaIsRejected()
    {
        model.addBanknote(danishNote("DK1", 50.0));
        assertThrows(IllegalArgumentException.class, () -> model.sortBanknotes("Colour"));
    }

    @Test public void uc2_searchIgnoresCase()
    {
        model.addBanknote(danishNote("DK1", 15.0));
        assertEquals(1, model.searchBanknotes("DENMARK").size());
        assertEquals(0, model.searchBanknotes("Japan").size());
    }

    // ---------------------------------------------------- UC3: edit / remove

    @Test public void uc3_editBanknoteKeepsFavorite()
    {
        Banknote original = danishNote("DK1", 50.0);
        model.addBanknote(original);
        model.toggleFavorite(original);
        model.updateBanknote(original, danishNote("DK1", 75.0));
        assertEquals(75.0, model.getTotalValue(), 0.0001);
        assertTrue(model.getAllBanknotes().get(0).isFavorite());
    }

    @Test public void uc3_removeBanknoteIsSaved()
    {
        Banknote note = danishNote("DK1", 50.0);
        model.addBanknote(note);
        model.removeBanknote(note);
        BanknoteModel reopened = new BanknoteModelManager(new MyFileHandler());
        assertEquals(0, reopened.getTotalBanknotes());
    }

    // ------------------------------------------- UC4: convert / update rate

    @Test public void uc4_sameCurrencyGivesSameAmount()
    {
        assertEquals(100.0, model.convertCurrency(100, eur, eur), 0.0001);
    }

    @Test public void uc4_missingCurrencyIsRejected()
    {
        assertThrows(IllegalArgumentException.class,
                () -> model.convertCurrency(100, null, dkk));
    }
}