package pl.projektma.api;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import pl.projektma.model.ExchangeRate;

import java.math.BigDecimal;
import java.io.IOException;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.HashMap;
import java.util.Map;

public class NbpApiClient implements ExchangeRateProvider {

    private static final String API_URL =
            "https://api.nbp.pl/api/exchangerates/tables/A?format=json";

    private final HttpClient httpClient;

    public NbpApiClient() {
        this.httpClient = HttpClient.newBuilder()
                .connectTimeout(Duration.ofSeconds(10))
                .build();
    }

    @Override
    public Map<String, ExchangeRate> fetchRates()
            throws IOException, InterruptedException {

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create(API_URL))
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

        JsonArray tables = JsonParser
                .parseString(response.body())
                .getAsJsonArray();

        if (tables.isEmpty()) {
            throw new IOException("NBP zwróciło pustą tabelę.");
        }

        JsonObject table = tables.get(0).getAsJsonObject();

        String effectiveDate = table
                .get("effectiveDate")
                .getAsString();

        JsonArray rates = table.getAsJsonArray("rates");

        Map<String, ExchangeRate> result = new HashMap<>();

        // Dodajemy PLN jako punkt odniesienia dla kursów NBP
        result.put(
                "PLN",
                new ExchangeRate(
                        "PLN",
                        "polski złoty",
                        BigDecimal.ONE,
                        effectiveDate
                )
        );

        for (int i = 0; i < rates.size(); i++) {

            JsonObject rateObject = rates
                    .get(i)
                    .getAsJsonObject();

            String currencyName = rateObject
                    .get("currency")
                    .getAsString();

            String code = rateObject
                    .get("code")
                    .getAsString();

            BigDecimal mid = rateObject
                    .get("mid")
                    .getAsBigDecimal();

            result.put(
                    code,
                    new ExchangeRate(
                            code,
                            currencyName,
                            mid,
                            effectiveDate
                    )
            );
        }

        return result;
    }
}
