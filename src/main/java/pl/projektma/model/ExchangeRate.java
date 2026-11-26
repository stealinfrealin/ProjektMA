package pl.projektma.model;

import java.math.BigDecimal;

public class ExchangeRate {

    private final String currencyCode;
    private final String currencyName;
    private final BigDecimal rate;
    private final String effectiveDate;

    public ExchangeRate(
            String currencyCode,
            String currencyName,
            BigDecimal rate,
            String effectiveDate
    ) {
        this.currencyCode = currencyCode;
        this.currencyName = currencyName;
        this.rate = rate;
        this.effectiveDate = effectiveDate;
    }

    public String getCurrencyCode() {
        return currencyCode;
    }

    public String getCurrencyName() {
        return currencyName;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public String getEffectiveDate() {
        return effectiveDate;
    }
}
