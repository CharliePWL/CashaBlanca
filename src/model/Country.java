package model;

import java.io.Serializable;

public class Country implements Serializable
{
    private static final long serialVersionUID = 1L;

    private String name;
    private String isoCode;

    public Country(String name, String isoCode)
    {
        setName(name);
        setIsoCode(isoCode);
    }

    public String getName()
    {
        return name;
    }

    public void setName(String name)
    {
        if (name == null || name.trim().isEmpty())
        {
            throw new IllegalArgumentException("Country name cannot be empty.");
        }
        this.name = name.trim();
    }

    public String getIsoCode()
    {
        return isoCode;
    }

    public void setIsoCode(String isoCode)
    {
        if (isoCode == null || isoCode.trim().isEmpty())
        {
            this.isoCode = "";
        }
        else
        {
            this.isoCode = isoCode.trim().toUpperCase();
        }
    }

    @Override
    public boolean equals(Object obj)
    {
        if (this == obj)
        {
            return true;
        }
        if (!(obj instanceof Country))
        {
            return false;
        }
        Country other = (Country) obj;
        return name.equalsIgnoreCase(other.name);
    }

    @Override
    public int hashCode()
    {
        return name.toLowerCase().hashCode();
    }

    @Override
    public String toString()
    {
        return isoCode.isEmpty() ? name : name + " (" + isoCode + ")";
    }
}
