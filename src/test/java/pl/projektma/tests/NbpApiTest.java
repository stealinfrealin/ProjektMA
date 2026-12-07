package pl.projektma.tests;

import pl.projektma.api.NbpApiClient;
import pl.projektma.model.ExchangeRate;

import java.io.IOException;
import java.util.Map;
import java.util.TreeMap;

public class NbpApiTest {

    public static void main(String[] args) {

        NbpApiClient apiClient = new NbpApiClient();

        System.out.println("================================");
        System.out.println("       TEST API NBP");
        System.out.println("================================");

        try {
            Map<String, ExchangeRate> rates = apiClient.fetchRates();

            if (rates == null || rates.isEmpty()) {
                throw new AssertionError(
                        "API NBP zwróciło pustą listę kursów."
                );
            }

            System.out.println("Połączenie z NBP: OK");
            System.out.println("Liczba pobranych walut: " + rates.size());
            System.out.println();

            System.out.println("Pobrane kursy:");

            Map<String, ExchangeRate> sortedRates =
                    new TreeMap<>(rates);

            for (Map.Entry<String, ExchangeRate> entry
                    : sortedRates.entrySet()) {

                ExchangeRate rate = entry.getValue();

                System.out.println(
                        rate.getCurrencyCode()
                                + " : "
                                + rate.getRate()
                                + " PLN"
                                + " | Data tabeli: "
                                + rate.getEffectiveDate()
                );
            }

            System.out.println();
            System.out.println("Test zakończony pomyślnie!");

        } catch (IOException e) {

            System.err.println("Błąd połączenia z NBP:");
            e.printStackTrace();

            throw new AssertionError(
                    "Nie udało się pobrać kursów z API NBP.", e
            );

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();

            System.err.println("Test został przerwany.");
            e.printStackTrace();

            throw new AssertionError(
                    "Przerwano pobieranie danych z API NBP.", e
            );
        }
    }
}
