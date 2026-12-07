package model;

import java.io.Serializable;
import java.util.Objects;

public abstract class Banknote implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String serialNumber;
    private double estimatedValue;
    private String condition;
    private boolean isFavorite;
    private Country country;
    private Denomination denomination;
    private Date printDate;
    private Currency currency;

    public Banknote(String serialNumber, double estimatedValue, String condition, Country country, Denomination denomination, Date printDate, Currency currency)
    {
        setSerialNumber(serialNumber);
        setEstimatedValue(estimatedValue);
        setCondition(condition);
        setCountry(country);
        setDenomination(denomination);
        setPrintDate(printDate);
        setCurrency(currency);
        this.isFavorite = false;
    }

    public String getSerialNumber()
    {
        return serialNumber;
    }

    public void setSerialNumber(String serialNumber)
    {
        if (serialNumber == null || serialNumber.isBlank())
        {
            throw new IllegalArgumentException("Invalid data: serial number is required");
        }
        this.serialNumber = serialNumber.trim();
    }

    public double getEstimatedValue()
    {
        return estimatedValue;
    }

    public void setEstimatedValue(double estimatedValue)
    {
        if (Double.isNaN(estimatedValue) || Double.isInfinite(estimatedValue) || estimatedValue < 0)
        {
            throw new IllegalArgumentException("Invalid data: estimated value must be a number of 0 or more");
        }
        this.estimatedValue = estimatedValue;
    }

    public String getCondition()
    {
        return condition;
    }

    public void setCondition(String condition)
    {
        if (condition == null || condition.isBlank())
        {
            throw new IllegalArgumentException("Invalid data: condition is required");
        }
        this.condition = condition.trim();
    }

    public Country getCountry()
    {
        return country;
    }

    public void setCountry(Country country)
    {
        if (country == null)
        {
            throw new IllegalArgumentException("Invalid data: country is required");
        }
        this.country = country;
    }

    public Denomination getDenomination()
    {
        return denomination;
    }

    public void setDenomination(Denomination denomination)
    {
        if (denomination == null)
        {
            throw new IllegalArgumentException("Invalid data: denomination is required");
        }
        this.denomination = denomination;
    }

    public Date getPrintDate()
    {
        return printDate.copy();
    }

    public void setPrintDate(Date printDate)
    {
        if (printDate == null)
        {
            throw new IllegalArgumentException("Invalid data: print year is required");
        }
        this.printDate = printDate.copy();
    }

    public Currency getCurrency()
    {
        return currency;
    }

    public void setCurrency(Currency currency)
    {
        if (currency == null)
        {
            throw new IllegalArgumentException("Invalid data: currency code is required");
        }
        this.currency = currency;
    }

    public boolean isFavorite()
    {
        return isFavorite;
    }

    public void setFavorite(boolean favorite)
    {
        this.isFavorite = favorite;
    }

    @Override public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }
        if (!(obj instanceof Banknote))
        {
            return false;
        }
        Banknote other = (Banknote) obj;
        return serialNumber.equals(other.serialNumber) && country.equals(other.country) && denomination.equals(other.denomination);
    }

    @Override public int hashCode()
    {
        return Objects.hash(serialNumber, country, denomination);
    }

    @Override
    public String toString()
    {
        return country.getName() + " " + denomination + " " + currency.getCode()
                + " (" + printDate + "), serial " + serialNumber;
    }
}

