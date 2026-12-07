package utils;

import model.Banknote;
import model.BanknoteList;
import model.Country;
import model.Currency;
import model.Date;
import model.Denomination;
import model.ExchangeRate;
import model.SpecialBanknote;
import model.StandardBanknote;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import java.io.EOFException;
import java.io.FileNotFoundException;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

class MyFileHandlerTest
{
    @TempDir Path tempDir;

    private MyFileHandler fileHandler;
    private Currency eur;
    private Currency jpy;

    @BeforeEach void setUp()
    {
        fileHandler = new MyFileHandler();
        eur = new Currency("EUR", "€");
        jpy = new Currency("JPY", "¥");
    }

    private String file(String name)
    {
        return tempDir.resolve(name).toString();
    }

    private void writeText(String name, String text) throws IOException
    {
        Files.writeString(tempDir.resolve(name), text, StandardCharsets.UTF_8);
    }

    private BanknoteList sampleList()
    {
        BanknoteList list = new BanknoteList();
        Banknote standard = new StandardBanknote("AB123", 12.5, "Good",
                new Country("Spain", "ES"), new Denomination(5), new Date(2002), eur);
        Banknote special = new SpecialBanknote("ZX-9", 250.75, "Very Good",
                new Country("Japan", "JP"), new Denomination(1000.5), new Date(1984), jpy,
                "Firma \"especial\" ñ", "Line one\nLine two");
        Banknote noIsoCode = new StandardBanknote("Q1", 0, "Poor",
                new Country("Atlantis", ""), new Denomination(0.25), new Date(1950), eur);
        special.setFavorite(true);
        list.addBanknote(standard);
        list.addBanknote(special);
        list.addBanknote(noIsoCode);
        return list;
    }

    /** Checks every field, not only the ones Banknote.equals looks at. */
    static void assertSameBanknote(Banknote expected, Banknote actual)
    {
        assertEquals(expected.getClass(), actual.getClass());
        assertEquals(expected.getSerialNumber(), actual.getSerialNumber());
        assertEquals(expected.getCountry().getName(), actual.getCountry().getName());
        assertEquals(expected.getCountry().getIsoCode(), actual.getCountry().getIsoCode());
        assertEquals(expected.getCurrency(), actual.getCurrency());
        assertEquals(expected.getDenomination(), actual.getDenomination());
        assertEquals(expected.getPrintDate().getYear(), actual.getPrintDate().getYear());
        assertEquals(expected.getCondition(), actual.getCondition());
        assertEquals(expected.getEstimatedValue(), actual.getEstimatedValue());
        assertEquals(expected.isFavorite(), actual.isFavorite());
        if (expected instanceof SpecialBanknote)
        {
            SpecialBanknote e = (SpecialBanknote) expected;
            SpecialBanknote a = (SpecialBanknote) actual;
            assertEquals(e.getPrintSignature(), a.getPrintSignature());
            assertEquals(e.getPersonalNote(), a.getPersonalNote());
        }
    }

    // ------------------------------------------------------------ save and load

    @Test void savesAndLoadsBanknoteListWithAllData() throws Exception
    {
        BanknoteList original = sampleList();
        fileHandler.writeToBinaryFile(file("banknotes.json"), original);

        Object loaded = fileHandler.readFromBinaryFile(file("banknotes.json"));

        BanknoteList loadedList = assertInstanceOf(BanknoteList.class, loaded);
        assertEquals(original.getSize(), loadedList.getSize());
        for (int i = 0; i < original.getSize(); i++)
        {
            assertSameBanknote(original.getBanknote(i), loadedList.getBanknote(i));
        }
    }

    @Test void createsTheRightBanknoteSubclass() throws Exception
    {
        fileHandler.writeToBinaryFile(file("banknotes.json"), sampleList());

        BanknoteList loaded = (BanknoteList) fileHandler.readFromBinaryFile(file("banknotes.json"));

        assertInstanceOf(StandardBanknote.class, loaded.getBanknote(0));
        assertInstanceOf(SpecialBanknote.class, loaded.getBanknote(1));
        assertInstanceOf(StandardBanknote.class, loaded.getBanknote(2));
    }

    @Test void savesAndLoadsExchangeRates() throws Exception
    {
        ArrayList<ExchangeRate> rates = new ArrayList<>();
        rates.add(new ExchangeRate(eur, jpy, 163.0));
        rates.add(new ExchangeRate(jpy, eur, 1.0 / 163.0));
        fileHandler.writeToBinaryFile(file("rates.json"), rates);

        List<?> loaded = assertInstanceOf(List.class,
                fileHandler.readFromBinaryFile(file("rates.json")));

        assertEquals(2, loaded.size());
        for (int i = 0; i < rates.size(); i++)
        {
            ExchangeRate expected = rates.get(i);
            ExchangeRate actual = assertInstanceOf(ExchangeRate.class, loaded.get(i));
            assertEquals(expected.getFromCurrency(), actual.getFromCurrency());
            assertEquals(expected.getToCurrency(), actual.getToCurrency());
            // exact: JSON keeps every digit of the double
            assertEquals(expected.getRate(), actual.getRate());
        }
    }

    @Test void savesAndLoadsAnEmptyBanknoteList() throws Exception
    {
        fileHandler.writeToBinaryFile(file("banknotes.json"), new BanknoteList());

        BanknoteList loaded = (BanknoteList) fileHandler.readFromBinaryFile(file("banknotes.json"));

        assertEquals(0, loaded.getSize());
    }

    @Test void savesAndLoadsAnEmptyList() throws Exception
    {
        fileHandler.writeToBinaryFile(file("rates.json"), new ArrayList<ExchangeRate>());

        List<?> loaded = (List<?>) fileHandler.readFromBinaryFile(file("rates.json"));

        assertTrue(loaded.isEmpty());
    }

    @Test void savingAgainReplacesTheOldContent() throws Exception
    {
        fileHandler.writeToBinaryFile(file("banknotes.json"), sampleList());
        fileHandler.writeToBinaryFile(file("banknotes.json"), new BanknoteList());

        BanknoteList loaded = (BanknoteList) fileHandler.readFromBinaryFile(file("banknotes.json"));

        assertEquals(0, loaded.getSize());
    }

    @Test void writesReadableJson() throws Exception
    {
        fileHandler.writeToBinaryFile(file("banknotes.json"), sampleList());

        String text = Files.readString(tempDir.resolve("banknotes.json"), StandardCharsets.UTF_8);

        assertTrue(text.contains("\"type\": \"BanknoteList\""));
        assertTrue(text.contains("\"kind\": \"special\""));
        assertTrue(text.contains("\"symbol\": \"€\""));
    }

    // ------------------------------------------------ missing, empty or bad files

    @Test void readingAMissingFileThrowsFileNotFoundException()
    {
        // BanknoteModelManager relies on this exception to start with an empty collection
        assertThrows(FileNotFoundException.class,
                () -> fileHandler.readFromBinaryFile(file("does-not-exist.json")));
    }

    @Test void readingAnEmptyFileThrowsEOFException() throws Exception
    {
        writeText("empty.json", "");

        assertThrows(EOFException.class, () -> fileHandler.readFromBinaryFile(file("empty.json")));
    }

    @Test void readingAFileWithOnlySpacesThrowsEOFException() throws Exception
    {
        writeText("blank.json", "  \n\t ");

        assertThrows(EOFException.class, () -> fileHandler.readFromBinaryFile(file("blank.json")));
    }

    @Test void readingBrokenJsonThrowsIOException() throws Exception
    {
        writeText("broken.json", "{ \"type\": \"BanknoteList\", \"data\": [ ");

        assertThrows(IOException.class, () -> fileHandler.readFromBinaryFile(file("broken.json")));
    }

    @Test void readingAnUnknownTypeThrowsClassNotFoundException() throws Exception
    {
        writeText("unknown.json", "{ \"type\": \"Spaceship\", \"data\": [] }");

        assertThrows(ClassNotFoundException.class,
                () -> fileHandler.readFromBinaryFile(file("unknown.json")));
    }

    @Test void readingAMissingFieldThrowsIOException() throws Exception
    {
        writeText("missing.json", "{ \"type\": \"BanknoteList\", \"data\": [ { \"kind\": \"standard\" } ] }");

        IOException e = assertThrows(IOException.class,
                () -> fileHandler.readFromBinaryFile(file("missing.json")));
        assertTrue(e.getMessage().contains("serialNumber"));
    }

    @Test void readingDataTheModelRejectsThrowsIOException() throws Exception
    {
        // a negative estimated value is refused by Banknote's validation
        writeText("invalid.json", "{ \"type\": \"BanknoteList\", \"data\": [ {"
                + "\"kind\": \"standard\", \"serialNumber\": \"A1\","
                + "\"country\": {\"name\": \"Spain\", \"isoCode\": \"ES\"},"
                + "\"currency\": {\"code\": \"EUR\", \"symbol\": \"E\"},"
                + "\"denomination\": 5, \"printYear\": 2000, \"condition\": \"Good\","
                + "\"estimatedValue\": -3, \"favorite\": false } ] }");

        assertThrows(IOException.class, () -> fileHandler.readFromBinaryFile(file("invalid.json")));
    }

    // ------------------------------------------------- hand-written JSON reader

    private static final String ONE_RATE = "\"from\": {\"code\": \"EUR\", \"symbol\": \"E\"},"
            + " \"to\": {\"code\": \"USD\", \"symbol\": \"$\"}";

    @Test void keepsSpecialCharactersInText() throws Exception
    {
        BanknoteList list = new BanknoteList();
        list.addBanknote(new SpecialBanknote("Q\\1/\"x\"", 1, "Good", new Country("Côte d'Ivoire", "CI"),
                new Denomination(5), new Date(2000), eur,
                "tab\there \u0001 end", "line\r\nbreak \u00F1 \u20AC \uD83D\uDCB5"));
        fileHandler.writeToBinaryFile(file("special.json"), list);

        BanknoteList loaded = (BanknoteList) fileHandler.readFromBinaryFile(file("special.json"));

        assertSameBanknote(list.getBanknote(0), loaded.getBanknote(0));
    }

    @Test void readsJsonWrittenWithoutSpacesAndWithEscapes() throws Exception
    {
        writeText("compact.json", "{\"type\":\"List\",\"elementType\":\"Currency\",\"data\":"
                + "[{\"code\":\"EUR\",\"symbol\":\"\\u20ac\"},{\"symbol\":\"\\\"$\\\"\",\"code\":\"USD\"}]}");

        List<?> loaded = (List<?>) fileHandler.readFromBinaryFile(file("compact.json"));

        assertEquals(List.of(new Currency("EUR", "\u20AC"), new Currency("USD", "\"$\"")), loaded);
    }

    @Test void readsAllNumberFormats() throws Exception
    {
        writeText("numbers.json", "{ \"type\": \"List\", \"elementType\": \"ExchangeRate\", \"data\": ["
                + "{" + ONE_RATE + ", \"rate\": 2},"
                + "{" + ONE_RATE + ", \"rate\": 0.5},"
                + "{" + ONE_RATE + ", \"rate\": 1.5E3},"
                + "{" + ONE_RATE + ", \"rate\": 25e-1} ] }");

        List<?> loaded = (List<?>) fileHandler.readFromBinaryFile(file("numbers.json"));

        assertEquals(2.0, ((ExchangeRate) loaded.get(0)).getRate());
        assertEquals(0.5, ((ExchangeRate) loaded.get(1)).getRate());
        assertEquals(1500.0, ((ExchangeRate) loaded.get(2)).getRate());
        assertEquals(2.5, ((ExchangeRate) loaded.get(3)).getRate());
    }

    @Test void rejectsTextThatIsNotJson() throws Exception
    {
        String[] broken = {
                "{ \"type\": \"List\", \"data\": [] } extra",      // text after the end
                "{ \"type\": \"List\", \"data\": [], }",           // trailing comma
                "{ type: \"List\", \"data\": [] }",                // name without quotes
                "{ 'type': 'List', 'data': [] }",                  // single quotes
                "{ \"type\": \"List\" \"data\": [] }",             // missing comma
                "{ \"type\": \"Li\nst\", \"data\": [] }",          // raw line break in text
                "{ \"type\": \"\\x\", \"data\": [] }",             // unknown escape
                "{ \"type\": \"\\u12\", \"data\": [] }",           // short \\u escape
                "{ \"type\": \"List\", \"data\": [01] }",          // leading zero
                "{ \"type\": \"List\", \"data\": [1.] }",          // dot without digits
                "{ \"type\": \"List\", \"data\": [tru] }",         // broken true
                "[ ]",                                             // not an object
        };
        for (int i = 0; i < broken.length; i++)
        {
            writeText("broken" + i + ".json", broken[i]);
            String name = file("broken" + i + ".json");
            assertThrows(IOException.class, () -> fileHandler.readFromBinaryFile(name),
                    "should reject: " + broken[i]);
        }
    }

    @Test void rejectsFieldsOfTheWrongType() throws Exception
    {
        writeText("wrong.json", "{ \"type\": \"List\", \"elementType\": \"ExchangeRate\", \"data\": ["
                + "{" + ONE_RATE + ", \"rate\": \"2\"} ] }");

        IOException e = assertThrows(IOException.class,
                () -> fileHandler.readFromBinaryFile(file("wrong.json")));
        assertTrue(e.getMessage().contains("rate"));
    }

    @Test void savingNaNThrowsAndKeepsTheOldFile() throws Exception
    {
        fileHandler.writeToBinaryFile(file("rates.json"), new ArrayList<ExchangeRate>());
        ArrayList<ExchangeRate> rates = new ArrayList<>();
        rates.add(new ExchangeRate(eur, jpy, Double.NaN));

        assertThrows(IOException.class, () -> fileHandler.writeToBinaryFile(file("rates.json"), rates));
        assertTrue(((List<?>) fileHandler.readFromBinaryFile(file("rates.json"))).isEmpty());
    }

    // -------------------------------------------------- objects it cannot save

    @Test void savingAnUnsupportedObjectThrowsAndKeepsTheOldFile() throws Exception
    {
        fileHandler.writeToBinaryFile(file("banknotes.json"), sampleList());

        assertThrows(IOException.class,
                () -> fileHandler.writeToBinaryFile(file("banknotes.json"), "just a string"));
        assertThrows(IOException.class,
                () -> fileHandler.writeToBinaryFile(file("banknotes.json"), null));

        BanknoteList loaded = (BanknoteList) fileHandler.readFromBinaryFile(file("banknotes.json"));
        assertEquals(3, loaded.getSize());
    }

    @Test void savingAListWithMixedTypesThrows()
    {
        ArrayList<Object> mixed = new ArrayList<>();
        mixed.add(eur);
        mixed.add(new Country("Spain", "ES"));

        assertThrows(IOException.class,
                () -> fileHandler.writeToBinaryFile(file("mixed.json"), mixed));
    }
}
