package pl.projektma.tests;

import pl.projektma.api.NbpApiClient;
import pl.projektma.model.ExchangeRate;
import pl.projektma.service.ConversionService;

import java.math.BigDecimal;
import java.util.Map;

public class ConversionServiceTest {

    public static void main(String[] args) {

        try {
            // Pobieramy aktualne kursy z NBP.
            NbpApiClient apiClient = new NbpApiClient();
            Map<String, ExchangeRate> rates = apiClient.fetchRates();

            // Tworzymy serwis przeliczający.
            ConversionService conversionService =
                    new ConversionService();

            System.out.println("================================");
            System.out.println("     TEST CONVERSION SERVICE");
            System.out.println("================================");

            // Test 1: PLN -> EUR
            BigDecimal plnToEur = conversionService.convert(
                    new BigDecimal("100"),
                    "PLN",
                    "EUR",
                    rates
            );

            System.out.println("100 PLN -> EUR: " + plnToEur);

            // Test 2: EUR -> PLN
            BigDecimal eurToPln = conversionService.convert(
                    new BigDecimal("100"),
                    "EUR",
                    "PLN",
                    rates
            );

            System.out.println("100 EUR -> PLN: " + eurToPln);

            // Test 3: USD -> GBP
            BigDecimal usdToGbp = conversionService.convert(
                    new BigDecimal("100"),
                    "USD",
                    "GBP",
                    rates
            );

            System.out.println("100 USD -> GBP: " + usdToGbp);

            // Test 4: PLN -> PLN
            BigDecimal plnToPln = conversionService.convert(
                    new BigDecimal("100"),
                    "PLN",
                    "PLN",
                    rates
            );

            System.out.println("100 PLN -> PLN: " + plnToPln);

            if (plnToPln.compareTo(new BigDecimal("100.00")) != 0) {
                throw new AssertionError("Błąd przeliczenia PLN na PLN.");
            }

            // Test 5: Przeliczenie w obie strony.
            BigDecimal backToPln = conversionService.convert(
                    plnToEur,
                    "EUR",
                    "PLN",
                    rates
            );

            System.out.println("100 PLN -> EUR -> PLN: " + backToPln);

            BigDecimal difference = backToPln
                    .subtract(new BigDecimal("100"))
                    .abs();

            if (difference.compareTo(new BigDecimal("0.05")) > 0) {
                throw new AssertionError(
                        "Zbyt duża różnica przy przeliczaniu w obie strony."
                );
            }

            // Test 6: Kwota ujemna powinna wywołać wyjątek.
            try {
                conversionService.convert(
                        new BigDecimal("-10"),
                        "PLN",
                        "EUR",
                        rates
                );

                throw new AssertionError(
                        "Nie wykryto nieprawidłowej kwoty ujemnej."
                );

            } catch (IllegalArgumentException expected) {
                System.out.println(
                        "Kwota ujemna: poprawnie wykryto wyjątek."
                );
            }

            System.out.println("\nWszystkie testy zakończone pomyślnie!");

        } catch (Exception e) {
            System.out.println("Test nie powiódł się:");
            e.printStackTrace();
        }
    }
}
