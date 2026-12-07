package model;

import java.io.Serializable;

public class ExchangeRate implements Serializable
{
    private static final long serialVersionUID = 1L;

    private double rate;
    private Currency fromCurrency;
    private Currency toCurrency;

    public ExchangeRate(Currency fromCurrency,Currency toCurrency ,double rate){
        this.fromCurrency = fromCurrency;
        this.toCurrency = toCurrency;
        this.rate = rate;
    }
    public double getRate(){
        return rate;
    }
    public void setRate(double rate){
        this.rate=rate;
    }
    public Currency getFromCurrency(){
        return fromCurrency;
    }
    public void setFromCurrency(Currency fromCurrency){
        this.fromCurrency=fromCurrency;
    }
    public Currency getToCurrency(){
        return toCurrency;
    }
    public void setToCurrency(Currency toCurrency){
        this.toCurrency=toCurrency;
    }

    @Override
    public String toString() {
        return "1 " + fromCurrency + " = " + rate + " " + toCurrency;
    }
}
