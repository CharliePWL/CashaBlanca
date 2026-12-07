package model;

import java.io.Serializable;
import java.time.Year;

public class Date implements Serializable
{
    private static final long serialVersionUID = 1L;

    private int year;

    public Date(int year)
    {
        setYear(year);
    }

    public int getYear()
    {
        return year;
    }

    public void setYear(int year)
    {
        int currentYear = Year.now().getValue();
        if (year <= 0 || year > currentYear)
        {
            throw new IllegalArgumentException(
                    "Print year must be between 1 and " + currentYear + ".");
        }
        this.year = year;
    }

    public Date copy()
    {
        return new Date(year);
    }

    @Override
    public String toString()
    {
        return String.valueOf(year);
    }
}
