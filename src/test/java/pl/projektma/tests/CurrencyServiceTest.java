package pl.projektma.tests;

import pl.projektma.api.NbpApiClient;
import pl.projektma.model.Currency;
import pl.projektma.model.ExchangeRate;
import pl.projektma.service.CurrencyService;

import java.util.Map;

public class CurrencyServiceTest {

    public static void main(String[] args) {

        try {
            // 1. Tworzymy klienta API NBP
            NbpApiClient apiClient = new NbpApiClient();

            // 2. Pobieramy aktualne kursy walut
            Map<String, ExchangeRate> rates = apiClient.fetchRates();

            // 3. Tworzymy serwis na podstawie pobranych kursów
            CurrencyService currencyService =
                    new CurrencyService(rates);

            System.out.println("\n================================");
            System.out.println("       TEST CURRENCY SERVICE");
            System.out.println("================================");

            System.out.println(
                    "Liczba dostępnych walut: "
                            + currencyService.getCurrencies().size()
            );

            // 4. Wyświetlamy wszystkie dostępne waluty
            for (Currency currency : currencyService.getCurrencies()) {
                System.out.println(currency);
            }

            // 5. Sprawdzamy wyszukiwanie waluty
            System.out.println("\nTest wyszukiwania EUR:");

            Currency euro = currencyService.getCurrencyByCode("EUR");

            if (euro != null) {
                System.out.println(euro);
            } else {
                System.out.println("Nie znaleziono waluty EUR.");
            }

            System.out.println("\nTest zakończony pomyślnie!");

        } catch (Exception e) {
            System.out.println("Wystąpił błąd podczas testu:");
            System.out.println(e.getMessage());
            e.printStackTrace();
        }
    }
}
