package pl.projektma.service;

import pl.projektma.api.HistoricalRateProvider;
import pl.projektma.model.HistoricalRate;

import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.TreeMap;
import java.util.function.Function;
import java.util.stream.Collectors;

public class HistoricalRateService {

    private final HistoricalRateProvider provider;

    public HistoricalRateService(HistoricalRateProvider provider) {
        this.provider = provider;
    }

    public List<HistoricalRate> getHistoricalRates(
            String baseCurrency,
            String targetCurrency,
            int days
    ) throws IOException, InterruptedException {

        if (baseCurrency == null || targetCurrency == null
                || baseCurrency.isBlank() || targetCurrency.isBlank()) {
            throw new IllegalArgumentException("Wybierz dwie waluty.");
        }

        if (baseCurrency.equalsIgnoreCase(targetCurrency)) {
            throw new IllegalArgumentException(
                    "Wybierz dwie różne waluty."
            );
        }

        if (days <= 0) {
            throw new IllegalArgumentException(
                    "Liczba dni musi być większa od zera."
            );
        }

        LocalDate endDate = LocalDate.now();
        LocalDate startDate = endDate.minusDays(days - 1L);

        List<HistoricalRate> baseRates = provider.fetchRates(
                baseCurrency, startDate, endDate
        );

        List<HistoricalRate> targetRates = provider.fetchRates(
                targetCurrency, startDate, endDate
        );

        Map<LocalDate, BigDecimal> targetRatesByDate =
                targetRates.stream().collect(
                        Collectors.toMap(
                                HistoricalRate::getDate,
                                HistoricalRate::getRate
                        )
                );

        List<HistoricalRate> result = new ArrayList<>();

        for (HistoricalRate baseRate : baseRates) {

            BigDecimal targetRate = targetRatesByDate.get(
                    baseRate.getDate()
            );

            if (targetRate == null
                    || targetRate.compareTo(BigDecimal.ZERO) == 0) {
                continue;
            }

            BigDecimal crossRate = baseRate.getRate().divide(
                    targetRate,
                    6,
                    java.math.RoundingMode.HALF_UP
            );

            result.add(
                    new HistoricalRate(
                            baseRate.getDate(),
                            crossRate
                    )
            );
        }

        return result;
    }
}
