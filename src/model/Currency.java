package model;

import java.io.Serializable;
import java.util.Objects;

public class Currency implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String code;
    private String symbol;

    public Currency(String code, String symbol)
    {
        setCode(code);
        setSymbol(symbol);
    }

    public String getCode()
    {
        return code;
    }

    public void setCode(String code)
    {
        if (code == null || code.trim().isEmpty())
        {
            throw new IllegalArgumentException("Currency code cannot be empty.");
        }
        this.code = code.trim().toUpperCase();
    }

    public String getSymbol()
    {
        return symbol;
    }

    public void setSymbol(String symbol)
    {
        if (symbol == null || symbol.trim().isEmpty())
        {
            throw new IllegalArgumentException("Currency symbol cannot be empty.");
        }
        this.symbol = symbol.trim();
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }
        if (obj == null || getClass() != obj.getClass())
        {
            return false;
        }
        Currency other = (Currency) obj;
        return Objects.equals(code, other.code) && Objects.equals(symbol, other.symbol);
    }

    @Override
    public int hashCode()
    {
        return Objects.hash(code, symbol);
    }

    @Override
    public String toString()
    {
        return code + " (" + symbol + ")";
    }
}
