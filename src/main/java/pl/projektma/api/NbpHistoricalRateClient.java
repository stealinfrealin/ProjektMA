package pl.projektma.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import pl.projektma.model.HistoricalRate;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public class NbpHistoricalRateClient implements HistoricalRateProvider {

    private final HttpClient httpClient;

    public NbpHistoricalRateClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public List<HistoricalRate> fetchRates(
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    ) throws IOException, InterruptedException {

        if (currencyCode == null || currencyCode.isBlank()) {
            throw new IllegalArgumentException("Nie podano kodu waluty.");
        }

        if (startDate == null || endDate == null
                || startDate.isAfter(endDate)) {
            throw new IllegalArgumentException("Nieprawidłowy zakres dat.");
        }

        String code = currencyCode.toUpperCase(Locale.ROOT);

        // PLN ma stały kurs odniesienia równy 1.
        if ("PLN".equals(code)) {
            List<HistoricalRate> result = new ArrayList<>();

            for (LocalDate date = startDate;
                 !date.isAfter(endDate);
                 date = date.plusDays(1)) {

                result.add(new HistoricalRate(date, BigDecimal.ONE));
            }

            return result;
        }

        List<HistoricalRate> result = new ArrayList<>();

        LocalDate currentStart = startDate;

        // API NBP obsługuje maksymalnie 93 dni w jednym zapytaniu.
        while (!currentStart.isAfter(endDate)) {

            LocalDate currentEnd = currentStart.plusDays(92);

            if (currentEnd.isAfter(endDate)) {
                currentEnd = endDate;
            }

            result.addAll(fetchPeriod(code, currentStart, currentEnd));

            currentStart = currentEnd.plusDays(1);
        }

        return result;
    }

    private List<HistoricalRate> fetchPeriod(
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    ) throws IOException, InterruptedException {

        String url = "https://api.nbp.pl/api/exchangerates/rates/A/"
                + currencyCode + "/"
                + startDate + "/"
                + endDate
                + "/?format=json";

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(url))
                .timeout(Duration.ofSeconds(15))
                .header("Accept", "application/json")
                .GET()
                .build();

        HttpResponse<String> response = httpClient.send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        if (response.statusCode() != 200) {
            throw new IOException(
                    "NBP API zwróciło kod HTTP: "
                            + response.statusCode()
            );
        }

        JsonObject table = JsonParser
                .parseString(response.body())
                .getAsJsonObject();

        JsonArray rates = table.getAsJsonArray("rates");

        List<HistoricalRate> result = new ArrayList<>();

        for (int i = 0; i < rates.size(); i++) {

            JsonObject rateObject = rates.get(i).getAsJsonObject();

            LocalDate date = LocalDate.parse(
                    rateObject.get("effectiveDate").getAsString()
            );

            BigDecimal mid = rateObject.get("mid").getAsBigDecimal();

            result.add(new HistoricalRate(date, mid));
        }

        return result;
    }
}
