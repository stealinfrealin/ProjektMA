package pl.projektma.tests;

import pl.projektma.model.ConversionRecord;
import pl.projektma.service.HistoryService;
import pl.projektma.service.StatisticsService;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StatisticsServiceTest {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("     TEST STATISTICS SERVICE");
        System.out.println("================================");

        // Test 1: Statystyki dla pustej historii.
        System.out.println("\nTEST 1: Pusta historia");

        StatisticsService emptyStatistics =
                new StatisticsService(new ArrayList<>());

        if (emptyStatistics.getTotalConversions() != 0
                || emptyStatistics.getConversionsLast7Days() != 0
                || !emptyStatistics.getMostUsedCurrency().equals("Brak danych")
                || !emptyStatistics.getDailyConversions().isEmpty()
                || !emptyStatistics.getFirstConversionDate().equals("Brak danych")
                || !emptyStatistics.getLastConversionDate().equals("Brak danych")) {

            throw new AssertionError(
                    "Nieprawidłowe statystyki dla pustej historii."
            );
        }

        System.out.println("TEST 1 ZALICZONY.");

        // Przygotowanie danych testowych.
        LocalDate today = LocalDate.now();

        ConversionRecord record1 = createRecord(today, "PLN");
        ConversionRecord record2 = createRecord(today, "PLN");
        ConversionRecord record3 = createRecord(today.minusDays(6), "EUR");
        ConversionRecord record4 = createRecord(today.minusDays(7), "USD");
        ConversionRecord record5 = createRecord(today.minusDays(2), "PLN");
        ConversionRecord record6 = createRecord(today.plusDays(1), "GBP");

        // Celowo niechronologiczna kolejność rekordów.
        List<ConversionRecord> history = new ArrayList<>(
                List.of(
                        record1,
                        record4,
                        record6,
                        record3,
                        record2,
                        record5
                )
        );

        StatisticsService statistics = new StatisticsService(history);

        // Test 2: Łączna liczba konwersji.
        System.out.println("\nTEST 2: Łączna liczba konwersji");

        if (statistics.getTotalConversions() != 6) {
            throw new AssertionError(
                    "Nieprawidłowa liczba wszystkich konwersji."
            );
        }

        System.out.println("TEST 2 ZALICZONY.");

        // Test 3: Konwersje z ostatnich 7 dni.
        System.out.println("\nTEST 3: Konwersje z ostatnich 7 dni");

        if (statistics.getConversionsLast7Days() != 4) {
            throw new AssertionError(
                    "Nieprawidłowa liczba konwersji z ostatnich 7 dni."
            );
        }

        System.out.println(
                "Poprawnie uwzględniono granicę 7 dni oraz pominięto "
                        + "starszy i przyszły rekord."
        );
        System.out.println("TEST 3 ZALICZONY.");

        // Test 4: Najczęściej używana waluta bazowa.
        System.out.println("\nTEST 4: Najczęściej używana waluta");

        if (!statistics.getMostUsedCurrency().equals("PLN")) {
            throw new AssertionError(
                    "Nieprawidłowo wskazano najczęściej używaną walutę."
            );
        }

        System.out.println("TEST 4 ZALICZONY.");

        // Test 5: Liczba konwersji w poszczególnych dniach.
        System.out.println("\nTEST 5: Dzienne statystyki konwersji");

        Map<LocalDate, Long> daily = statistics.getDailyConversions();

        if (daily.size() != 5
                || !Long.valueOf(2).equals(daily.get(today))
                || !Long.valueOf(1).equals(daily.get(today.minusDays(6)))
                || !Long.valueOf(1).equals(daily.get(today.minusDays(7)))
                || !Long.valueOf(1).equals(daily.get(today.minusDays(2)))
                || !Long.valueOf(1).equals(daily.get(today.plusDays(1)))) {

            throw new AssertionError(
                    "Nieprawidłowe dzienne zestawienie konwersji."
            );
        }

        System.out.println("TEST 5 ZALICZONY.");

        // Test 6: Data pierwszej i ostatniej konwersji.
        System.out.println("\nTEST 6: Pierwsza i ostatnia konwersja");

        String expectedFirstDate = today.minusDays(7).toString();
        String expectedLastDate = today.plusDays(1).toString();

        if (!statistics.getFirstConversionDate().equals(expectedFirstDate)
                || !statistics.getLastConversionDate().equals(expectedLastDate)) {

            throw new AssertionError(
                    "Nieprawidłowe daty pierwszej lub ostatniej konwersji."
            );
        }

        System.out.println("TEST 6 ZALICZONY.");

        // Test 7: Aktualizacja statystyk po dodaniu rekordu do historii.
        System.out.println("\nTEST 7: Aktualizacja statystyk na żywo");

        HistoryService historyService = new HistoryService();

        StatisticsService liveStatistics =
                new StatisticsService(historyService.getHistory());

        historyService.addRecord(createRecord(today, "EUR"));

        if (liveStatistics.getTotalConversions() != 1
                || !liveStatistics.getMostUsedCurrency().equals("EUR")) {

            throw new AssertionError(
                    "Statystyki nie uwzględniły nowego rekordu."
            );
        }

        System.out.println("TEST 7 ZALICZONY.");

        System.out.println(
                "\nWSZYSTKIE TESTY STATISTICS SERVICE ZAKOŃCZONE POMYŚLNIE!"
        );
    }

    private static ConversionRecord createRecord(
            LocalDate date,
            String currency
    ) {
        return new ConversionRecord(
                LocalDateTime.of(date, LocalTime.of(12, 0)),
                currency,
                new BigDecimal("100.00"),
                Map.of("EUR", new BigDecimal("23.50"))
        );
    }
}
