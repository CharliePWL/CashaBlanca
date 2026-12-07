package model;

public class StandardBanknote extends Banknote
{
    private static final long serialVersionUID = 1L;

    public StandardBanknote(String serialNumber, double estimatedValue,
                            String condition, Country country, Denomination denomination,
                            Date printDate, Currency currency)
    {
        super(serialNumber, estimatedValue, condition, country, denomination,
                printDate, currency);
    }
}
