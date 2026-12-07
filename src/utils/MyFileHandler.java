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

import java.io.EOFException;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.NotSerializableException;
import java.io.OutputStreamWriter;
import java.io.Writer;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Saves and loads the model as JSON files, written and read by hand (no external libraries).
 * <p>
 * The methods keep their old names ("binary") so the rest of the project did not have to change,
 * but the files are now plain JSON. Every file looks like this:
 * <pre>
 * { "type": "BanknoteList", "data": [ ...banknotes... ] }
 * { "type": "List", "elementType": "ExchangeRate", "data": [ ...rates... ] }
 * </pre>
 * "type" tells the reader which object to create. Each banknote has a "kind"
 * ("standard" or "special"), so the right subclass of Banknote is created when loading.
 * Objects are created through their constructors, so the model's validation also checks the file.
 * <p>
 * While working, JSON is kept in plain Java objects: an object is a Map, an array a List,
 * text a String, a number a Double, true/false a Boolean and null is null.
 */
public class MyFileHandler
{
    private static final String TYPE_BANKNOTE_LIST = "BanknoteList";
    private static final String TYPE_LIST = "List";
    private static final String KIND_STANDARD = "standard";
    private static final String KIND_SPECIAL = "special";

    /**
     * Saves a BanknoteList, or a List of Banknote, ExchangeRate, Currency or Country objects.
     *
     * @throws IOException if the object cannot be saved as JSON or the file cannot be written.
     *                     The file is not touched when the object cannot be saved.
     */
    public void writeToBinaryFile(String fileName, Object obj) throws IOException
    {
        // build the whole text first, so a problem does not leave a half-written file
        StringBuilder json = new StringBuilder();
        writeValue(json, toJson(obj), 0);
        json.append('\n');

        try (Writer out = new OutputStreamWriter(new FileOutputStream(fileName),
                StandardCharsets.UTF_8))
        {
            out.write(json.toString());
        }
    }

    /**
     * Loads what writeToBinaryFile saved.
     *
     * @throws java.io.FileNotFoundException if the file does not exist
     * @throws EOFException                  if the file is empty
     * @throws IOException                   if the file is not valid JSON or holds invalid data
     * @throws ClassNotFoundException        if the file holds a type this class does not know
     */
    public Object readFromBinaryFile(String fileName) throws IOException, ClassNotFoundException
    {
        String text;
        try (InputStream in = new FileInputStream(fileName))
        {
            text = new String(in.readAllBytes(), StandardCharsets.UTF_8);
        }
        if (text.isBlank())
        {
            throw new EOFException("File " + fileName + " is empty");
        }

        try
        {
            Object root = new JsonParser(text).parseDocument();
            return fromJson(asObject(root, "file"));
        }
        catch (JsonException | IllegalArgumentException e)
        {
            throw new IOException("File " + fileName + " has invalid data: " + e.getMessage(), e);
        }
    }

    // ------------------------------------------------- model objects -> JSON values

    private Map<String, Object> toJson(Object obj) throws NotSerializableException
    {
        Map<String, Object> root = new LinkedHashMap<>();
        List<Object> data = new ArrayList<>();
        if (obj instanceof BanknoteList)
        {
            root.put("type", TYPE_BANKNOTE_LIST);
            for (Banknote banknote : ((BanknoteList) obj).getAllBanknotes())
            {
                data.add(banknoteToJson(banknote));
            }
        }
        else if (obj instanceof List)
        {
            List<?> list = (List<?>) obj;
            root.put("type", TYPE_LIST);
            if (!list.isEmpty())
            {
                String elementType = elementTypeOf(list);
                root.put("elementType", elementType);
                for (Object element : list)
                {
                    data.add(elementToJson(elementType, element));
                }
            }
        }
        else
        {
            String type = (obj == null) ? "null" : obj.getClass().getName();
            throw new NotSerializableException("Cannot save " + type + " as JSON");
        }
        root.put("data", data);
        return root;
    }

    /** The type name of the list's elements; all of them must be of that same type. */
    private String elementTypeOf(List<?> list) throws NotSerializableException
    {
        String elementType = elementTypeOf(list.get(0));
        for (Object element : list)
        {
            if (!elementType.equals(elementTypeOf(element)))
            {
                throw new NotSerializableException(
                        "Cannot save a list that mixes different types as JSON");
            }
        }
        return elementType;
    }

    private String elementTypeOf(Object element) throws NotSerializableException
    {
        if (element instanceof Banknote)
        {
            return "Banknote";
        }
        if (element instanceof ExchangeRate)
        {
            return "ExchangeRate";
        }
        if (element instanceof Currency)
        {
            return "Currency";
        }
        if (element instanceof Country)
        {
            return "Country";
        }
        String type = (element == null) ? "null" : element.getClass().getName();
        throw new NotSerializableException("Cannot save a list of " + type + " as JSON");
    }

    private Map<String, Object> elementToJson(String elementType, Object element)
    {
        switch (elementType)
        {
            case "Banknote":
                return banknoteToJson((Banknote) element);
            case "ExchangeRate":
                return exchangeRateToJson((ExchangeRate) element);
            case "Currency":
                return currencyToJson((Currency) element);
            default:
                return countryToJson((Country) element);
        }
    }

    private Map<String, Object> banknoteToJson(Banknote banknote)
    {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("kind", banknote instanceof SpecialBanknote ? KIND_SPECIAL : KIND_STANDARD);
        json.put("serialNumber", banknote.getSerialNumber());
        json.put("country", countryToJson(banknote.getCountry()));
        json.put("currency", currencyToJson(banknote.getCurrency()));
        json.put("denomination", banknote.getDenomination().getValue());
        json.put("printYear", banknote.getPrintDate().getYear());
        json.put("condition", banknote.getCondition());
        json.put("estimatedValue", banknote.getEstimatedValue());
        json.put("favorite", banknote.isFavorite());
        if (banknote instanceof SpecialBanknote)
        {
            SpecialBanknote special = (SpecialBanknote) banknote;
            json.put("printSignature", special.getPrintSignature());
            json.put("personalNote", special.getPersonalNote());
        }
        return json;
    }

    private Map<String, Object> exchangeRateToJson(ExchangeRate rate)
    {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("from", currencyToJson(rate.getFromCurrency()));
        json.put("to", currencyToJson(rate.getToCurrency()));
        json.put("rate", rate.getRate());
        return json;
    }

    private Map<String, Object> currencyToJson(Currency currency)
    {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("code", currency.getCode());
        json.put("symbol", currency.getSymbol());
        return json;
    }

    private Map<String, Object> countryToJson(Country country)
    {
        Map<String, Object> json = new LinkedHashMap<>();
        json.put("name", country.getName());
        json.put("isoCode", country.getIsoCode());
        return json;
    }

    // ------------------------------------------------------- JSON values -> text

    /** Writes a value as JSON text, indented with two spaces per level. */
    private void writeValue(StringBuilder out, Object value, int indent)
            throws NotSerializableException
    {
        if (value == null)
        {
            out.append("null");
        }
        else if (value instanceof String)
        {
            writeString(out, (String) value);
        }
        else if (value instanceof Boolean || value instanceof Integer)
        {
            out.append(value);
        }
        else if (value instanceof Double)
        {
            double number = (Double) value;
            if (Double.isNaN(number) || Double.isInfinite(number))
            {
                throw new NotSerializableException("JSON cannot hold the number " + number);
            }
            out.append(number);
        }
        else if (value instanceof Map)
        {
            Map<?, ?> map = (Map<?, ?>) value;
            if (map.isEmpty())
            {
                out.append("{}");
                return;
            }
            out.append("{\n");
            int i = 0;
            for (Map.Entry<?, ?> entry : map.entrySet())
            {
                indent(out, indent + 1);
                writeString(out, (String) entry.getKey());
                out.append(": ");
                writeValue(out, entry.getValue(), indent + 1);
                out.append(++i < map.size() ? ",\n" : "\n");
            }
            indent(out, indent);
            out.append('}');
        }
        else if (value instanceof List)
        {
            List<?> list = (List<?>) value;
            if (list.isEmpty())
            {
                out.append("[]");
                return;
            }
            out.append("[\n");
            for (int i = 0; i < list.size(); i++)
            {
                indent(out, indent + 1);
                writeValue(out, list.get(i), indent + 1);
                out.append(i < list.size() - 1 ? ",\n" : "\n");
            }
            indent(out, indent);
            out.append(']');
        }
        else
        {
            throw new NotSerializableException("Cannot save " + value.getClass().getName());
        }
    }

    private void indent(StringBuilder out, int indent)
    {
        out.append("  ".repeat(indent));
    }

    /** Writes text between quotes, escaping the characters JSON does not allow as they are. */
    private void writeString(StringBuilder out, String text)
    {
        out.append('"');
        for (char c : text.toCharArray())
        {
            switch (c)
            {
                case '"':
                    out.append("\\\"");
                    break;
                case '\\':
                    out.append("\\\\");
                    break;
                case '\n':
                    out.append("\\n");
                    break;
                case '\r':
                    out.append("\\r");
                    break;
                case '\t':
                    out.append("\\t");
                    break;
                case '\b':
                    out.append("\\b");
                    break;
                case '\f':
                    out.append("\\f");
                    break;
                default:
                    if (c < 0x20)
                    {
                        out.append(String.format("\\u%04x", (int) c));
                    }
                    else
                    {
                        out.append(c);
                    }
            }
        }
        out.append('"');
    }

    // ------------------------------------------------------- text -> JSON values

    /** A problem in the JSON text or in its content. */
    private static class JsonException extends RuntimeException
    {
        JsonException(String message)
        {
            super(message);
        }
    }

    /** Reads JSON text, one character at a time. */
    private static class JsonParser
    {
        private final String text;
        private int pos;

        JsonParser(String text)
        {
            this.text = text;
            this.pos = 0;
        }

        /** Reads one value and checks that nothing else follows it. */
        Object parseDocument()
        {
            Object value = parseValue();
            skipWhitespace();
            if (pos < text.length())
            {
                throw error("unexpected text after the end");
            }
            return value;
        }

        private Object parseValue()
        {
            skipWhitespace();
            if (pos >= text.length())
            {
                throw error("unexpected end of file");
            }
            char c = text.charAt(pos);
            switch (c)
            {
                case '{':
                    return parseObject();
                case '[':
                    return parseArray();
                case '"':
                    return parseString();
                case 't':
                    expectWord("true");
                    return Boolean.TRUE;
                case 'f':
                    expectWord("false");
                    return Boolean.FALSE;
                case 'n':
                    expectWord("null");
                    return null;
                default:
                    if (c == '-' || (c >= '0' && c <= '9'))
                    {
                        return parseNumber();
                    }
                    throw error("unexpected character '" + c + "'");
            }
        }

        private Map<String, Object> parseObject()
        {
            Map<String, Object> map = new LinkedHashMap<>();
            pos++; // {
            skipWhitespace();
            if (peek() == '}')
            {
                pos++;
                return map;
            }
            while (true)
            {
                skipWhitespace();
                if (peek() != '"')
                {
                    throw error("expected a field name in quotes");
                }
                String key = parseString();
                skipWhitespace();
                expect(':');
                map.put(key, parseValue());
                skipWhitespace();
                if (peek() == ',')
                {
                    pos++;
                }
                else
                {
                    expect('}');
                    return map;
                }
            }
        }

        private List<Object> parseArray()
        {
            List<Object> list = new ArrayList<>();
            pos++; // [
            skipWhitespace();
            if (peek() == ']')
            {
                pos++;
                return list;
            }
            while (true)
            {
                list.add(parseValue());
                skipWhitespace();
                if (peek() == ',')
                {
                    pos++;
                }
                else
                {
                    expect(']');
                    return list;
                }
            }
        }

        private String parseString()
        {
            StringBuilder result = new StringBuilder();
            pos++; // opening quote
            while (true)
            {
                if (pos >= text.length())
                {
                    throw error("text is missing its closing quote");
                }
                char c = text.charAt(pos++);
                if (c == '"')
                {
                    return result.toString();
                }
                if (c < 0x20)
                {
                    throw error("line breaks and control characters must be escaped");
                }
                if (c != '\\')
                {
                    result.append(c);
                    continue;
                }
                if (pos >= text.length())
                {
                    throw error("text is missing its closing quote");
                }
                char escaped = text.charAt(pos++);
                switch (escaped)
                {
                    case '"':
                    case '\\':
                    case '/':
                        result.append(escaped);
                        break;
                    case 'n':
                        result.append('\n');
                        break;
                    case 'r':
                        result.append('\r');
                        break;
                    case 't':
                        result.append('\t');
                        break;
                    case 'b':
                        result.append('\b');
                        break;
                    case 'f':
                        result.append('\f');
                        break;
                    case 'u':
                        if (pos + 4 > text.length()
                                || !text.substring(pos, pos + 4).matches("[0-9a-fA-F]{4}"))
                        {
                            throw error("invalid \\u escape");
                        }
                        result.append((char) Integer.parseInt(text.substring(pos, pos + 4), 16));
                        pos += 4;
                        break;
                    default:
                        throw error("invalid escape \\" + escaped);
                }
            }
        }

        private Double parseNumber()
        {
            int start = pos;
            while (pos < text.length() && "+-0123456789.eE".indexOf(text.charAt(pos)) >= 0)
            {
                pos++;
            }
            String number = text.substring(start, pos);
            // the exact number format JSON allows
            if (!number.matches("-?(0|[1-9][0-9]*)(\\.[0-9]+)?([eE][+-]?[0-9]+)?"))
            {
                throw error("invalid number " + number);
            }
            return Double.parseDouble(number);
        }

        private void expectWord(String word)
        {
            if (!text.startsWith(word, pos))
            {
                throw error("unexpected text");
            }
            pos += word.length();
        }

        private void expect(char c)
        {
            if (peek() != c)
            {
                throw error("expected '" + c + "'");
            }
            pos++;
        }

        private char peek()
        {
            if (pos >= text.length())
            {
                throw error("unexpected end of file");
            }
            return text.charAt(pos);
        }

        private void skipWhitespace()
        {
            while (pos < text.length() && " \t\r\n".indexOf(text.charAt(pos)) >= 0)
            {
                pos++;
            }
        }

        private JsonException error(String message)
        {
            // line number helps when someone edits the file by hand
            int line = 1;
            for (int i = 0; i < pos && i < text.length(); i++)
            {
                if (text.charAt(i) == '\n')
                {
                    line++;
                }
            }
            return new JsonException("not valid JSON at line " + line + ": " + message);
        }
    }

    // ------------------------------------------------- JSON values -> model objects

    private Object fromJson(Map<String, Object> root) throws ClassNotFoundException
    {
        String type = getString(root, "type");
        List<Object> data = getArray(root, "data");

        if (type.equals(TYPE_BANKNOTE_LIST))
        {
            BanknoteList banknoteList = new BanknoteList();
            for (Object element : data)
            {
                banknoteList.addBanknote(banknoteFromJson(asObject(element, "banknote")));
            }
            return banknoteList;
        }
        if (type.equals(TYPE_LIST))
        {
            ArrayList<Object> list = new ArrayList<>();
            if (data.isEmpty())
            {
                return list;
            }
            String elementType = getString(root, "elementType");
            for (Object element : data)
            {
                list.add(elementFromJson(elementType, asObject(element, elementType)));
            }
            return list;
        }
        throw new ClassNotFoundException("Unknown type in file: " + type);
    }

    private Object elementFromJson(String elementType, Map<String, Object> json)
            throws ClassNotFoundException
    {
        switch (elementType)
        {
            case "Banknote":
                return banknoteFromJson(json);
            case "ExchangeRate":
                return exchangeRateFromJson(json);
            case "Currency":
                return currencyFromJson(json);
            case "Country":
                return countryFromJson(json);
            default:
                throw new ClassNotFoundException("Unknown element type in file: " + elementType);
        }
    }

    private Banknote banknoteFromJson(Map<String, Object> json)
    {
        String kind = getString(json, "kind");
        String serialNumber = getString(json, "serialNumber");
        Country country = countryFromJson(getObject(json, "country"));
        Currency currency = currencyFromJson(getObject(json, "currency"));
        Denomination denomination = new Denomination(getDouble(json, "denomination"));
        Date printDate = new Date(getInt(json, "printYear"));
        String condition = getString(json, "condition");
        double estimatedValue = getDouble(json, "estimatedValue");

        Banknote banknote;
        if (kind.equals(KIND_SPECIAL))
        {
            banknote = new SpecialBanknote(serialNumber, estimatedValue, condition, country,
                    denomination, printDate, currency,
                    getString(json, "printSignature"), getString(json, "personalNote"));
        }
        else if (kind.equals(KIND_STANDARD))
        {
            banknote = new StandardBanknote(serialNumber, estimatedValue, condition, country,
                    denomination, printDate, currency);
        }
        else
        {
            throw new JsonException("unknown banknote kind \"" + kind + "\"");
        }
        banknote.setFavorite(getBoolean(json, "favorite"));
        return banknote;
    }

    private ExchangeRate exchangeRateFromJson(Map<String, Object> json)
    {
        return new ExchangeRate(currencyFromJson(getObject(json, "from")),
                currencyFromJson(getObject(json, "to")), getDouble(json, "rate"));
    }

    private Currency currencyFromJson(Map<String, Object> json)
    {
        return new Currency(getString(json, "code"), getString(json, "symbol"));
    }

    private Country countryFromJson(Map<String, Object> json)
    {
        return new Country(getString(json, "name"), getString(json, "isoCode"));
    }

    // ----------------------------------------- helpers with clear error messages

    @SuppressWarnings("unchecked")
    private Map<String, Object> asObject(Object value, String what)
    {
        if (!(value instanceof Map))
        {
            throw new JsonException(what + " must be a JSON object");
        }
        return (Map<String, Object>) value;
    }

    private Object getValue(Map<String, Object> json, String name)
    {
        Object value = json.get(name);
        if (value == null)
        {
            throw new JsonException("missing field \"" + name + "\"");
        }
        return value;
    }

    private Map<String, Object> getObject(Map<String, Object> json, String name)
    {
        return asObject(getValue(json, name), "\"" + name + "\"");
    }

    @SuppressWarnings("unchecked")
    private List<Object> getArray(Map<String, Object> json, String name)
    {
        Object value = getValue(json, name);
        if (!(value instanceof List))
        {
            throw new JsonException("\"" + name + "\" must be a JSON array");
        }
        return (List<Object>) value;
    }

    private String getString(Map<String, Object> json, String name)
    {
        Object value = getValue(json, name);
        if (!(value instanceof String))
        {
            throw new JsonException("\"" + name + "\" must be text");
        }
        return (String) value;
    }

    private double getDouble(Map<String, Object> json, String name)
    {
        Object value = getValue(json, name);
        if (!(value instanceof Double))
        {
            throw new JsonException("\"" + name + "\" must be a number");
        }
        return (Double) value;
    }

    private int getInt(Map<String, Object> json, String name)
    {
        double number = getDouble(json, name);
        if (number != Math.rint(number) || Math.abs(number) > Integer.MAX_VALUE)
        {
            throw new JsonException("\"" + name + "\" must be a whole number");
        }
        return (int) number;
    }

    private boolean getBoolean(Map<String, Object> json, String name)
    {
        Object value = getValue(json, name);
        if (!(value instanceof Boolean))
        {
            throw new JsonException("\"" + name + "\" must be true or false");
        }
        return (Boolean) value;
    }
}
