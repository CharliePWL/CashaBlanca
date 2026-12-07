package model;

public class SpecialBanknote extends Banknote
{
    private static final long serialVersionUID = 1L;

    private String printSignature;
    private String personalNote;

    public SpecialBanknote(String serialNumber, double estimatedValue, String condition, Country country, Denomination denomination, Date printDate, Currency currency, String printSignature, String personalNote)
    {
        super(serialNumber, estimatedValue, condition, country, denomination, printDate, currency);
        setPrintSignature(printSignature);
        setPersonalNote(personalNote);
    }

    public String getPrintSignature()
    {
        return printSignature;
    }

    public void setPrintSignature(String printSignature)
    {
        this.printSignature = (printSignature == null) ? "" : printSignature.trim();
    }

    public String getPersonalNote()
    {
        return personalNote;
    }

    public void setPersonalNote(String personalNote)
    {
        this.personalNote = (personalNote == null) ? "" : personalNote.trim();
    }

    @Override
    public String toString()
    {
        return super.toString() + " [Signature: " + (printSignature.isEmpty() ? "None" : printSignature) + ", Note: " + (personalNote.isEmpty() ? "None" : personalNote) + "]";
    }
}
