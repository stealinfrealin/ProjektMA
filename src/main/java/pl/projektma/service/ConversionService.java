package pl.projektma.service;

import pl.projektma.model.ExchangeRate;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

public class ConversionService {

    public BigDecimal convert(
            BigDecimal amount,
            String fromCurrency,
            String toCurrency,
            Map<String, ExchangeRate> rates) {

        if (amount == null || amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Kwota nie może być ujemna ani pusta.");
        }

        if (fromCurrency == null || toCurrency == null) {
            throw new IllegalArgumentException("Nie wybrano waluty.");
        }

        ExchangeRate fromRate = rates.get(fromCurrency.toUpperCase());
        ExchangeRate toRate = rates.get(toCurrency.toUpperCase());

        if (fromRate == null || toRate == null) {
            throw new IllegalArgumentException("Brak kursu dla wybranej waluty.");
        }

        if (toRate.getRate().compareTo(BigDecimal.ZERO) == 0) {
            throw new ArithmeticException("Kurs docelowej waluty nie może wynosić zero.");
        }

        return amount
                .multiply(fromRate.getRate())
                .divide(toRate.getRate(), 2, RoundingMode.HALF_UP);
    }
}
