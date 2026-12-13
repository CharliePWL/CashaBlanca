package model;

import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import utils.MyFileHandler;

import java.io.File;

import static org.junit.jupiter.api.Assertions.*;

public class BanknoteModelManagerTest
{
    // The manager saves to these files. They are moved away during each test
    // and put back afterwards, so the tests never touch your real collection.
    private static final String[] DATA_FILES = {"banknotes.bin", "rates.bin"};

    private BanknoteModel model;
    private Currency eur;
    private Currency dkk;
    private Banknote banknote;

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
        banknote = new StandardBanknote("DK1", 50.0, "Fine",
                new Country("Denmark", "DK"), new Denomination(100), new Date(1999),
                dkk);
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

    @Test public void addedBanknoteIsSavedAndLoadedAgain()
    {
        model.addBanknote(banknote);
        BanknoteModel reopened = new BanknoteModelManager(new MyFileHandler());
        assertEquals(1, reopened.getTotalBanknotes());
    }

    @Test public void toggleFavorite()
    {
        model.addBanknote(banknote);
        model.toggleFavorite(banknote);
        assertEquals(1, model.getFavorites().size());
    }

    @Test public void convertCurrency()
    {
        // default rate EUR -> DKK is 7.4627
        assertEquals(746.27, model.convertCurrency(100, eur, dkk), 0.0001);
    }

    @Test public void updateExchangeRate()
    {
        model.updateExchangeRate(eur, dkk, 8.0);
        assertEquals(8.0, model.getExchangeRate(eur, dkk), 0.0001);
    }
}
