package pl.projektma.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;

public class ConversionRecord {

    private final LocalDateTime date;
    private final String baseCurrency;
    private final BigDecimal baseAmount;
    private final Map<String, BigDecimal> results;

    public ConversionRecord(LocalDateTime date,
                            String baseCurrency,
                            BigDecimal baseAmount,
                            Map<String, BigDecimal> results) {

        this.date = date;
        this.baseCurrency = baseCurrency;
        this.baseAmount = baseAmount;
        this.results = Map.copyOf(results);
    }

    public LocalDateTime getDate() {
        return date;
    }

    public String getBaseCurrency() {
        return baseCurrency;
    }

    public BigDecimal getBaseAmount() {
        return baseAmount;
    }

    public Map<String, BigDecimal> getResults() {
        return results;
    }
}
