package pl.projektma.tests;

import pl.projektma.model.ConversionRecord;
import pl.projektma.util.FileManager;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Map;

public class FileManagerTest {

    public static void main(String[] args) {

        System.out.println("================================");
        System.out.println("        TEST FILE MANAGER");
        System.out.println("================================");

        Path tempDirectory = null;

        try {
            // Tworzymy osobny katalog przeznaczony wyłącznie do testów.
            tempDirectory = Files.createTempDirectory("projektma-test-");

            Path testFile = tempDirectory.resolve("history-test.json");

            FileManager fileManager = new FileManager(testFile);

            // Przygotowujemy przykładowe rekordy.
            ConversionRecord record1 = new ConversionRecord(
                    LocalDateTime.of(2026, 12, 1, 10, 15),
                    "PLN",
                    new BigDecimal("100.00"),
                    Map.of(
                            "EUR", new BigDecimal("23.50"),
                            "USD", new BigDecimal("25.00")
                    )
            );

            ConversionRecord record2 = new ConversionRecord(
                    LocalDateTime.of(2026, 12, 2, 14, 30),
                    "EUR",
                    new BigDecimal("50.00"),
                    Map.of(
                            "PLN", new BigDecimal("215.00")
                    )
            );

            // Test 1: Odczyt nieistniejącego pliku.
            System.out.println("\nTEST 1: Odczyt nieistniejącego pliku");

            List<ConversionRecord> emptyHistory =
                    fileManager.loadHistory();

            if (!emptyHistory.isEmpty()) {
                throw new AssertionError(
                        "Nieistniejący plik powinien zwrócić pustą historię."
                );
            }

            System.out.println("TEST 1 ZALICZONY.");

            // Test 2: Zapis historii do pliku.
            System.out.println("\nTEST 2: Zapis historii do pliku");

            List<ConversionRecord> testHistory =
                    List.of(record1, record2);

            fileManager.saveHistory(testHistory);

            if (!Files.exists(testFile)) {
                throw new AssertionError(
                        "Plik historii nie został utworzony."
                );
            }

            if (Files.size(testFile) == 0) {
                throw new AssertionError(
                        "Plik historii jest pusty."
                );
            }

            System.out.println("Plik historii został poprawnie utworzony.");
            System.out.println("TEST 2 ZALICZONY.");

            // Test 3: Odczyt i porównanie zapisanych danych.
            System.out.println("\nTEST 3: Odczyt zapisanej historii");

            List<ConversionRecord> loadedHistory =
                    fileManager.loadHistory();

            if (loadedHistory.size() != 2) {
                throw new AssertionError(
                        "Nieprawidłowa liczba odczytanych rekordów."
                );
            }

            ConversionRecord loadedRecord1 = loadedHistory.get(0);
            ConversionRecord loadedRecord2 = loadedHistory.get(1);

            if (!loadedRecord1.getDate().equals(record1.getDate())
                    || !loadedRecord1.getBaseCurrency().equals(
                    record1.getBaseCurrency())
                    || loadedRecord1.getBaseAmount().compareTo(
                    record1.getBaseAmount()) != 0
                    || !loadedRecord1.getResults().equals(
                    record1.getResults())) {

                throw new AssertionError(
                        "Dane pierwszego rekordu nie zgadzają się."
                );
            }

            if (!loadedRecord2.getDate().equals(record2.getDate())
                    || !loadedRecord2.getBaseCurrency().equals(
                    record2.getBaseCurrency())
                    || loadedRecord2.getBaseAmount().compareTo(
                    record2.getBaseAmount()) != 0
                    || !loadedRecord2.getResults().equals(
                    record2.getResults())) {

                throw new AssertionError(
                        "Dane drugiego rekordu nie zgadzają się."
                );
            }

            System.out.println(
                    "Odczytane rekordy odpowiadają zapisanym danym."
            );
            System.out.println("TEST 3 ZALICZONY.");

            // Test 4: Zapis pustej historii.
            System.out.println("\nTEST 4: Zapis pustej historii");

            fileManager.saveHistory(List.of());

            List<ConversionRecord> clearedHistory =
                    fileManager.loadHistory();

            if (!clearedHistory.isEmpty()) {
                throw new AssertionError(
                        "Po zapisaniu pustej historii dane nadal istnieją."
                );
            }

            String fileContent = Files.readString(testFile).trim();

            if (!fileContent.equals("[]")) {
                throw new AssertionError(
                        "Plik nie zawiera pustej tablicy JSON."
                );
            }

            System.out.println(
                    "Pusta historia została poprawnie zapisana jako []."
            );
            System.out.println("TEST 4 ZALICZONY.");

            System.out.println(
                    "\nWSZYSTKIE TESTY FILE MANAGER ZAKOŃCZONE POMYŚLNIE!"
            );

        } catch (Exception e) {

            System.out.println("\nTEST NIE POWIÓDŁ SIĘ:");
            e.printStackTrace();

            throw new AssertionError("Błąd testu FileManager.", e);

        } finally {

            // Usuwamy wyłącznie plik i katalog utworzone na potrzeby testu.
            if (tempDirectory != null) {
                try {
                    Files.deleteIfExists(
                            tempDirectory.resolve("history-test.json")
                    );

                    Files.deleteIfExists(tempDirectory);

                    System.out.println(
                            "\nTymczasowe pliki testowe zostały usunięte."
                    );

                } catch (Exception e) {
                    System.out.println(
                            "Nie udało się usunąć plików tymczasowych: "
                                    + e.getMessage()
                    );
                }
            }
        }
    }
}
