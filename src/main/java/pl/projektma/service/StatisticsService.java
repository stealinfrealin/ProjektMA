
package pl.projektma.service;

import pl.projektma.model.ConversionRecord;

import java.time.LocalDate;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class StatisticsService {

    private final List<ConversionRecord> history;

    public StatisticsService(List<ConversionRecord> history) {
        this.history = history;
    }

    public int getTotalConversions() {
        return history.size();
    }

    public long getConversionsLast7Days() {
        LocalDate today = LocalDate.now();
        LocalDate weekAgo = today.minusDays(6);

        return history.stream()
                .filter(record -> {
                    LocalDate date = record.getDate().toLocalDate();
                    return !date.isBefore(weekAgo)
                            && !date.isAfter(today);
                })
                .count();
    }

    public String getMostUsedCurrency() {
        return history.stream()
                .map(ConversionRecord::getBaseCurrency)
                .filter(currency -> currency != null)
                .collect(
                        java.util.stream.Collectors.groupingBy(
                                currency -> currency,
                                java.util.stream.Collectors.counting()
                        )
                )
                .entrySet()
                .stream()
                .max(Map.Entry.comparingByValue())
                .map(Map.Entry::getKey)
                .orElse("Brak danych");
    }

    public Map<LocalDate, Long> getDailyConversions() {
        Map<LocalDate, Long> result = new HashMap<>();

        for (ConversionRecord record : history) {
            LocalDate date = record.getDate().toLocalDate();
            result.merge(date, 1L, Long::sum);
        }

        return result;
    }

    public String getFirstConversionDate() {
        return history.stream()
                .map(ConversionRecord::getDate)
                .min(Comparator.naturalOrder())
                .map(date -> date.toLocalDate().toString())
                .orElse("Brak danych");
    }

    public String getLastConversionDate() {
        return history.stream()
                .map(ConversionRecord::getDate)
                .max(Comparator.naturalOrder())
                .map(date -> date.toLocalDate().toString())
                .orElse("Brak danych");
    }
}
