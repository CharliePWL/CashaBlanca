package model;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;
import utils.MyFileHandler;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class BanknoteModelManagerTest
{
    @TempDir Path tempDir;

    /** Real JSON files, but inside the test's temporary folder instead of the project folder. */
    private class TempDirFileHandler extends MyFileHandler
    {
        boolean failWrites = false;

        @Override public void writeToBinaryFile(String fileName, Object obj) throws IOException
        {
            if (failWrites)
            {
                throw new IOException("disk full");
            }
            super.writeToBinaryFile(tempDir.resolve(fileName).toString(), obj);
        }

        @Override public Object readFromBinaryFile(String fileName)
                throws IOException, ClassNotFoundException
        {
            return super.readFromBinaryFile(tempDir.resolve(fileName).toString());
        }
    }

    private TempDirFileHandler fileHandler;
    private BanknoteModelManager manager;
    private Currency eur;
    private Currency usd;

    @BeforeEach void setUp()
    {
        fileHandler = new TempDirFileHandler();
        manager = new BanknoteModelManager(fileHandler);
        eur = manager.getCurrencies().get(0);
        usd = manager.getCurrencies().get(1);
    }

    private Banknote standard(String serial)
    {
        return new StandardBanknote(serial, 10, "Good", new Country("Spain", "ES"),
                new Denomination(5), new Date(2000), eur);
    }

    private Banknote special(String serial)
    {
        return new SpecialBanknote(serial, 99.5, "Fine", new Country("Japan", "JP"),
                new Denomination(1000), new Date(1984), manager.getCurrencies().get(4),
                "Signed", "Gift");
    }

    @Test void startsEmptyWhenThereAreNoFiles()
    {
        assertEquals(0, manager.getTotalBanknotes());
        assertEquals(5, manager.getCurrencies().size());
    }

    @Test void startsEmptyWhenTheFilesAreEmpty() throws IOException
    {
        Files.writeString(tempDir.resolve("banknotes.json"), "");
        Files.writeString(tempDir.resolve("rates.json"), "");

        BanknoteModelManager fresh = new BanknoteModelManager(new TempDirFileHandler());

        assertEquals(0, fresh.getTotalBanknotes());
        assertEquals(1.08, fresh.getExchangeRate(eur, usd), 1e-9);
    }

    @Test void savesToJsonFiles()
    {
        manager.addBanknote(standard("A1"));

        assertTrue(Files.exists(tempDir.resolve("banknotes.json")));
        assertTrue(Files.exists(tempDir.resolve("rates.json")));
    }

    @Test void aNewManagerLoadsWhatWasSaved()
    {
        manager.addBanknote(standard("A1"));
        manager.addBanknote(special("B2"));
        manager.toggleFavorite(manager.getAllBanknotes().get(1));
        manager.updateExchangeRate(eur, usd, 1.25);

        BanknoteModelManager reloaded = new BanknoteModelManager(new TempDirFileHandler());

        assertEquals(2, reloaded.getTotalBanknotes());
        Banknote first = reloaded.getAllBanknotes().get(0);
        SpecialBanknote second = assertInstanceOf(SpecialBanknote.class,
                reloaded.getAllBanknotes().get(1));
        assertInstanceOf(StandardBanknote.class, first);
        assertFalse(first.isFavorite());
        assertTrue(second.isFavorite());
        assertEquals("Signed", second.getPrintSignature());
        assertEquals("Gift", second.getPersonalNote());
        assertEquals(1.25, reloaded.getExchangeRate(eur, usd));
        assertEquals(1 / 1.25, reloaded.getExchangeRate(usd, eur));
    }

    @Test void removeAndUpdateAreSaved()
    {
        Banknote a = standard("A1");
        Banknote b = standard("B1");
        manager.addBanknote(a);
        manager.addBanknote(b);
        manager.toggleFavorite(a);

        manager.removeBanknote(b);
        manager.updateBanknote(a, standard("A9"));

        BanknoteModelManager reloaded = new BanknoteModelManager(new TempDirFileHandler());
        assertEquals(1, reloaded.getTotalBanknotes());
        Banknote only = reloaded.getAllBanknotes().get(0);
        assertEquals("A9", only.getSerialNumber());
        assertTrue(only.isFavorite(), "an edited banknote keeps its favorite mark");
    }

    @Test void updateToADuplicateKeepsTheOldBanknote()
    {
        Banknote a = standard("A1");
        manager.addBanknote(a);
        manager.addBanknote(standard("B1"));

        assertThrows(IllegalArgumentException.class, () -> manager.updateBanknote(a, standard("B1")));
        assertEquals(2, manager.getTotalBanknotes());
        assertTrue(manager.getAllBanknotes().contains(a));
    }

    @Test void failedSaveUndoesTheChange()
    {
        Banknote a = standard("A1");
        manager.addBanknote(a);
        fileHandler.failWrites = true;

        assertThrows(IllegalStateException.class, () -> manager.addBanknote(standard("B1")));
        assertThrows(IllegalStateException.class, () -> manager.removeBanknote(a));
        assertThrows(IllegalStateException.class, () -> manager.updateBanknote(a, standard("C1")));
        assertThrows(IllegalStateException.class, () -> manager.toggleFavorite(a));
        assertThrows(IllegalStateException.class, () -> manager.updateExchangeRate(eur, usd, 2));

        assertEquals(1, manager.getTotalBanknotes());
        assertEquals("A1", manager.getAllBanknotes().get(0).getSerialNumber());
        assertFalse(a.isFavorite());
        assertEquals(1.08, manager.getExchangeRate(eur, usd), 1e-9);
    }

    @Test void convertsCurrencies()
    {
        assertEquals(108, manager.convertCurrency(100, eur, usd), 1e-9);
        assertEquals(100, manager.convertCurrency(108, usd, eur), 1e-9);
        assertEquals(1.0, manager.getExchangeRate(eur, eur));
    }

    @Test void rejectsInvalidConversionsAndRates()
    {
        assertThrows(IllegalArgumentException.class, () -> manager.convertCurrency(0, eur, usd));
        assertThrows(IllegalArgumentException.class, () -> manager.convertCurrency(Double.NaN, eur, usd));
        assertThrows(IllegalArgumentException.class, () -> manager.convertCurrency(5, null, usd));
        assertThrows(IllegalArgumentException.class, () -> manager.updateExchangeRate(eur, eur, 2));
        assertThrows(IllegalArgumentException.class, () -> manager.updateExchangeRate(eur, usd, -1));
        assertThrows(IllegalArgumentException.class,
                () -> manager.getExchangeRate(eur, new Currency("CHF", "Fr")));
    }

    @Test void statisticsAndQueries()
    {
        Banknote a = standard("A1");
        manager.addBanknote(a);
        manager.addBanknote(special("B2"));
        manager.toggleFavorite(a);

        assertEquals(2, manager.getTotalBanknotes());
        assertEquals(109.5, manager.getTotalValue());
        assertEquals(2, manager.getUniqueCountriesCount());
        assertEquals(1, manager.getFavorites().size());
        assertEquals(1, manager.searchBanknotes("jap").size());
        assertEquals(1, manager.filterByCondition("fine").size());
        assertEquals("B2", manager.sortBanknotes("year").get(0).getSerialNumber());
    }
}
