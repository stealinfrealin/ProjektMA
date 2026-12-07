package pl.projektma.tests;

import pl.projektma.api.ExchangeRateProvider;
import pl.projektma.model.ExchangeRate;
import pl.projektma.service.RefreshService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.Map;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicInteger;

public class RefreshServiceTest {

    public static void main(String[] args) {

        System.out.println("==============================");
        System.out.println("      TEST REFRESH SERVICE");
        System.out.println("==============================");

        try {
            testSuccessfulRefresh();
            testErrorPreservesPreviousRates();

            System.out.println(
                    "\nWSZYSTKIE TESTY ZAKOŃCZONE POMYŚLNIE!"
            );

        } catch (Exception e) {
            System.err.println("\nTEST NIE POWIÓDŁ SIĘ:");
            e.printStackTrace();

            throw new AssertionError(
                    "Niepowodzenie RefreshServiceTest.", e
            );
        }
    }

    private static void testSuccessfulRefresh() throws Exception {

        System.out.println("\nTEST 1: Poprawne pobieranie kursów");

        Map<String, ExchangeRate> testRates = Map.of(
                "PLN", new ExchangeRate(
                        "PLN", "polski złoty",
                        BigDecimal.ONE, "2026-11-25"
                ),
                "EUR", new ExchangeRate(
                        "EUR", "euro",
                        new BigDecimal("4.48"), "2026-11-25"
                )
        );

        ExchangeRateProvider provider = () -> testRates;

        RefreshService service = new RefreshService(provider);

        CountDownLatch latch = new CountDownLatch(1);

        try {
            service.start(
                    rates -> {
                        System.out.println(
                                "Otrzymano kursy: " + rates.size()
                        );
                        latch.countDown();
                    },
                    error -> System.out.println(
                            "Błąd: " + error.getMessage()
                    )
            );

            if (!latch.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError(
                        "Nie otrzymano kursów w ciągu 5 sekund."
                );
            }

            if (!service.getLatestRates().containsKey("EUR")) {
                throw new AssertionError(
                        "Brak kursu EUR w zapisanych danych."
                );
            }

            if (service.getLastSuccessfulUpdate() == null) {
                throw new AssertionError(
                        "Nie zapisano daty ostatniej aktualizacji."
                );
            }

            System.out.println(
                    "Kurs EUR: "
                            + service.getLatestRates().get("EUR").getRate()
            );

            System.out.println(
                    "Data aktualizacji: "
                            + service.getLastSuccessfulUpdate()
            );

            System.out.println("TEST 1 ZALICZONY.");

        } finally {
            service.stop();
        }
    }

    private static void testErrorPreservesPreviousRates()
            throws Exception {

        System.out.println(
                "\nTEST 2: Zachowanie kursów po błędzie"
        );
        System.out.println(
                "TEST 2 zostanie wykonany po 30 sekundach..."
        );

        AtomicInteger callCount = new AtomicInteger(0);

        Map<String, ExchangeRate> testRates = Map.of(
                "PLN", new ExchangeRate(
                        "PLN", "polski złoty",
                        BigDecimal.ONE, "2026-11-25"
                ),
                "EUR", new ExchangeRate(
                        "EUR", "euro",
                        new BigDecimal("4.48"), "2026-11-25"
                )
        );

        ExchangeRateProvider provider = () -> {
            if (callCount.incrementAndGet() == 1) {
                return testRates;
            }

            throw new IOException(
                    "Symulowany brak połączenia."
            );
        };

        RefreshService service = new RefreshService(provider);

        CountDownLatch successLatch = new CountDownLatch(1);
        CountDownLatch errorLatch = new CountDownLatch(1);

        try {
            service.start(
                    rates -> successLatch.countDown(),
                    error -> {
                        System.out.println(
                                "Poprawnie wykryto błąd: "
                                        + error.getMessage()
                        );
                        errorLatch.countDown();
                    }
            );

            if (!successLatch.await(5, TimeUnit.SECONDS)) {
                throw new AssertionError(
                        "Nie udało się pobrać początkowych kursów."
                );
            }

            Map<String, ExchangeRate> previousRates =
                    Map.copyOf(service.getLatestRates());

            if (!errorLatch.await(35, TimeUnit.SECONDS)) {
                throw new AssertionError(
                        "Nie wykryto błędu podczas kolejnego odświeżenia."
                );
            }

            if (!service.getLatestRates().equals(previousRates)) {
                throw new AssertionError(
                        "Ostatnie poprawne kursy zostały zmienione."
                );
            }

            System.out.println(
                    "Ostatnie poprawne kursy zostały zachowane."
            );

            System.out.println("TEST 2 ZALICZONY.");

        } finally {
            service.stop();
        }
    }
}
