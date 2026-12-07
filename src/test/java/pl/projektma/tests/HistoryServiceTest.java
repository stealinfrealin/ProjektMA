package pl.projektma.tests;

import pl.projektma.model.ConversionRecord;
import pl.projektma.service.HistoryService;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.List;

public class HistoryServiceTest {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("      TEST HISTORY SERVICE");
        System.out.println("================================");

        try {
            HistoryService historyService = new HistoryService();

            ConversionRecord record1 = new ConversionRecord(
                    LocalDateTime.of(2026, 12, 1, 10, 0),
                    "PLN",
                    new BigDecimal("100"),
                    Map.of(
                            "EUR", new BigDecimal("23.50"),
                            "USD", new BigDecimal("25.00")
                    )
            );

            ConversionRecord record2 = new ConversionRecord(
                    LocalDateTime.of(2026, 12, 2, 12, 30),
                    "EUR",
                    new BigDecimal("50"),
                    Map.of(
                            "PLN", new BigDecimal("215.00")
                    )
            );

            // Test 1: Dodawanie rekordu.
            System.out.println("\nTEST 1: Dodawanie rekordu");

            historyService.addRecord(record1);

            if (historyService.getHistory().size() != 1) {
                throw new AssertionError(
                        "Nieprawidłowa liczba rekordów po dodaniu."
                );
            }

            if (historyService.getHistory().get(0) != record1) {
                throw new AssertionError(
                        "Dodany rekord nie znajduje się w historii."
                );
            }

            System.out.println("TEST 1 ZALICZONY.");

            // Test 2: Dodawanie kolejnych rekordów.
            System.out.println("\nTEST 2: Dodawanie kolejnych rekordów");

            historyService.addRecord(record2);

            if (historyService.getHistory().size() != 2) {
                throw new AssertionError(
                        "Historia powinna zawierać dwa rekordy."
                );
            }

            System.out.println("TEST 2 ZALICZONY.");

            // Test 3: Ochrona listy historii przed modyfikacją.
            System.out.println("\nTEST 3: Ochrona listy historii");

            List<ConversionRecord> history =
                    historyService.getHistory();

            try {
                history.add(record1);

                throw new AssertionError(
                        "Lista historii pozwala na bezpośrednią modyfikację."
                );

            } catch (UnsupportedOperationException expected) {
                System.out.println(
                        "Bezpośrednia modyfikacja listy została zablokowana."
                );
            }

            if (historyService.getHistory().size() != 2) {
                throw new AssertionError(
                        "Zawartość historii uległa nieoczekiwanej zmianie."
                );
            }

            System.out.println("TEST 3 ZALICZONY.");

            // Test 4: Czyszczenie historii.
            System.out.println("\nTEST 4: Czyszczenie historii");

            historyService.clearHistory();

            if (!historyService.getHistory().isEmpty()) {
                throw new AssertionError(
                        "Historia nie została poprawnie wyczyszczona."
                );
            }

            System.out.println("TEST 4 ZALICZONY.");

            // Test 5: Dodawanie rekordu po wyczyszczeniu historii.
            System.out.println(
                    "\nTEST 5: Dodawanie rekordu po wyczyszczeniu"
            );

            historyService.addRecord(record1);

            if (historyService.getHistory().size() != 1) {
                throw new AssertionError(
                        "Nie można poprawnie dodawać rekordów po czyszczeniu."
                );
            }

            System.out.println("TEST 5 ZALICZONY.");

            System.out.println(
                    "\nWSZYSTKIE TESTY HISTORY SERVICE ZAKOŃCZONE POMYŚLNIE!"
            );

        } catch (Exception e) {
            System.out.println("\nTEST NIE POWIÓDŁ SIĘ:");
            e.printStackTrace();
            throw new AssertionError("Błąd testu HistoryService.", e);
        }
    }
}
