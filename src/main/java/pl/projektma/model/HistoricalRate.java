package pl.projektma.model;

import java.math.BigDecimal;
import java.time.LocalDate;

public class HistoricalRate {

    private final LocalDate date;
    private final BigDecimal rate;

    public HistoricalRate(LocalDate date, BigDecimal rate) {
        this.date = date;
        this.rate = rate;
    }

    public LocalDate getDate() {
        return date;
    }

    public BigDecimal getRate() {
        return rate;
    }
}
