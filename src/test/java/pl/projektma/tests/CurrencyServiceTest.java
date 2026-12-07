package pl.projektma.tests;

import pl.projektma.api.NbpApiClient;
import pl.projektma.model.Currency;
import pl.projektma.model.ExchangeRate;
import pl.projektma.service.CurrencyService;

import java.util.Map;

public class CurrencyServiceTest {

    public static void main(String[] args) {

        try {
            // Pobieramy aktualne kursy z API NBP.
            NbpApiClient apiClient = new NbpApiClient();
            Map<String, ExchangeRate> rates = apiClient.fetchRates();

            // Tworzymy serwis na podstawie pobranych kursów.
            CurrencyService currencyService =
                    new CurrencyService(rates);

            System.out.println("\n================================");
            System.out.println("       TEST CURRENCY SERVICE");
            System.out.println("================================");

            // Test 1: Lista walut nie może być pusta.
            int currencyCount = currencyService.getCurrencies().size();

            if (currencyCount == 0) {
                throw new AssertionError(
                        "Lista dostępnych walut jest pusta."
                );
            }

            System.out.println(
                    "Liczba dostępnych walut: " + currencyCount + " [OK]"
            );

            // Test 2: Wyświetlenie dostępnych walut.
            for (Currency currency : currencyService.getCurrencies()) {
                System.out.println(currency);
            }

            // Test 3: Wyszukiwanie EUR.
            System.out.println("\nTest wyszukiwania EUR:");

            Currency euro = currencyService.getCurrencyByCode("EUR");

            if (euro == null) {
                throw new AssertionError(
                        "Nie znaleziono waluty EUR."
                );
            }

            System.out.println(euro + " [OK]");

            // Test 4: Wyszukiwanie powinno ignorować wielkość liter.
            Currency euroLowerCase =
                    currencyService.getCurrencyByCode("eur");

            if (euroLowerCase == null
                    || !euroLowerCase.getCode().equals("EUR")) {
                throw new AssertionError(
                        "Wyszukiwanie EUR nie działa poprawnie "
                                + "dla małych liter."
                );
            }

            System.out.println(
                    "Wyszukiwanie EUR małymi literami: [OK]"
            );

            // Test 5: XDR nie powinno być dostępne na liście GUI.
            Currency xdr = currencyService.getCurrencyByCode("XDR");

            if (xdr != null) {
                throw new AssertionError(
                        "Waluta XDR nie powinna znajdować się na liście."
                );
            }

            System.out.println("Pomijanie waluty XDR: [OK]");

            // Test 6: Nieprawidłowy kod nie powinien zwrócić waluty.
            Currency unknown =
                    currencyService.getCurrencyByCode("XYZ");

            if (unknown != null) {
                throw new AssertionError(
                        "Nieznany kod waluty XYZ zwrócił wynik."
                );
            }

            System.out.println(
                    "Obsługa nieznanego kodu waluty: [OK]"
            );

            System.out.println(
                    "\nWszystkie testy zakończone pomyślnie!"
            );

        } catch (Exception e) {
            System.err.println("Test nie powiódł się:");
            e.printStackTrace();
            throw new AssertionError(
                    "Niepowodzenie CurrencyServiceTest.", e
            );
        }
    }
}
