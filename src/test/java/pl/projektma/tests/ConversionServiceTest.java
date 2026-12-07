package pl.projektma.tests;

import pl.projektma.model.ExchangeRate;
import pl.projektma.service.ConversionService;

import java.math.BigDecimal;
import java.util.Map;

public class ConversionServiceTest {

    public static void main(String[] args) {

        // Kontrolowane kursy – niezależne od aktualnych danych NBP.
        // Wszystkie wartości wyrażone są względem PLN.
        Map<String, ExchangeRate> rates = Map.of(
                "PLN", new ExchangeRate(
                        "PLN", "polski złoty",
                        new BigDecimal("1.0"), "TEST"
                ),
                "EUR", new ExchangeRate(
                        "EUR", "euro",
                        new BigDecimal("4.0"), "TEST"
                ),
                "USD", new ExchangeRate(
                        "USD", "dolar amerykański",
                        new BigDecimal("4.0"), "TEST"
                ),
                "GBP", new ExchangeRate(
                        "GBP", "funt brytyjski",
                        new BigDecimal("5.0"), "TEST"
                )
        );

        ConversionService conversionService = new ConversionService();

        System.out.println("================================");
        System.out.println("     TEST CONVERSION SERVICE");
        System.out.println("================================");

        // Test 1: PLN -> EUR
        BigDecimal plnToEur = conversionService.convert(
                new BigDecimal("100"), "PLN", "EUR", rates
        );
        assertEquals("25.00", plnToEur, "100 PLN -> EUR");
        System.out.println("100 PLN -> EUR: " + plnToEur + " [OK]");

        // Test 2: EUR -> PLN
        BigDecimal eurToPln = conversionService.convert(
                new BigDecimal("100"), "EUR", "PLN", rates
        );
        assertEquals("400.00", eurToPln, "100 EUR -> PLN");
        System.out.println("100 EUR -> PLN: " + eurToPln + " [OK]");

        // Test 3: USD -> GBP
        BigDecimal usdToGbp = conversionService.convert(
                new BigDecimal("100"), "USD", "GBP", rates
        );
        assertEquals("80.00", usdToGbp, "100 USD -> GBP");
        System.out.println("100 USD -> GBP: " + usdToGbp + " [OK]");

        // Test 4: PLN -> PLN
        BigDecimal plnToPln = conversionService.convert(
                new BigDecimal("100"), "PLN", "PLN", rates
        );
        assertEquals("100.00", plnToPln, "100 PLN -> PLN");
        System.out.println("100 PLN -> PLN: " + plnToPln + " [OK]");

        // Test 5: Kwota ujemna powinna wywołać wyjątek.
        try {
            conversionService.convert(
                    new BigDecimal("-10"), "PLN", "EUR", rates
            );

            throw new AssertionError(
                    "Nie wykryto nieprawidłowej kwoty ujemnej."
            );

        } catch (IllegalArgumentException expected) {
            System.out.println("Kwota ujemna: poprawnie wykryto wyjątek. [OK]");
        }

        System.out.println("\nWszystkie testy zakończone pomyślnie!");
    }

    private static void assertEquals(
            String expected,
            BigDecimal actual,
            String testName
    ) {
        if (actual.compareTo(new BigDecimal(expected)) != 0) {
            throw new AssertionError(
                    testName + " – oczekiwano: " + expected
                            + ", otrzymano: " + actual
            );
        }
    }
}
