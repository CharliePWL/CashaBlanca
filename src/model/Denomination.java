package model;

import java.io.Serializable;

public class Denomination implements Serializable
{
    private static final long serialVersionUID = 1L;

    private double value;

    public Denomination(double value)
    {
        setValue(value);
    }

    public double getValue()
    {
        return value;
    }

    public void setValue(double value)
    {
        if (!(value > 0) || Double.isInfinite(value))
        {
            throw new IllegalArgumentException(
                    "Denomination value must be greater than zero.");
        }
        this.value = value;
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
        Denomination other = (Denomination) obj;
        return Double.compare(other.value, value) == 0;
    }

    @Override
    public int hashCode()
    {
        return Double.hashCode(value);
    }

    @Override
    public String toString()
    {
        if (value == (long) value)
        {
            return String.valueOf((long) value);
        }
        return String.valueOf(value);
    }
}
