package pl.projektma.service;

import pl.projektma.api.ExchangeRateProvider;
import pl.projektma.model.ExchangeRate;

import java.io.IOException;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public class RefreshService {

    private static final long REFRESH_INTERVAL = 30;

    private final ExchangeRateProvider rateProvider;

    private final ScheduledExecutorService scheduler =
            Executors.newSingleThreadScheduledExecutor();

    private volatile Map<String, ExchangeRate> latestRates = Map.of();

    private volatile LocalDateTime lastSuccessfulUpdate;

    private volatile boolean started = false;

    public RefreshService(ExchangeRateProvider rateProvider) {
        this.rateProvider = rateProvider;
    }

    public void start(
            Consumer<Map<String, ExchangeRate>> onSuccess,
            Consumer<Exception> onError) {

        if (started) {
            return;
        }

        started = true;

        scheduler.scheduleAtFixedRate(
                () -> refreshRates(onSuccess, onError),
                0,
                REFRESH_INTERVAL,
                TimeUnit.SECONDS
        );
    }

    private void refreshRates(
            Consumer<Map<String, ExchangeRate>> onSuccess,
            Consumer<Exception> onError) {

        try {
            Map<String, ExchangeRate> newRates =
                    rateProvider.fetchRates();

            if (newRates == null || newRates.isEmpty()) {
                throw new IOException("Nie otrzymano kursów walut.");
            }

            latestRates = Map.copyOf(newRates);

            lastSuccessfulUpdate = LocalDateTime.now();

            onSuccess.accept(latestRates);

        } catch (InterruptedException e) {

            Thread.currentThread().interrupt();
            onError.accept(e);

        } catch (IOException | RuntimeException e) {

            onError.accept(e);
        }
    }

    public Map<String, ExchangeRate> getLatestRates() {
        return latestRates;
    }

    public LocalDateTime getLastSuccessfulUpdate() {
        return lastSuccessfulUpdate;
    }

    public void stop() {
        scheduler.shutdownNow();
    }
}
