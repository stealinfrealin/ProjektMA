package pl.projektma.util;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;

import pl.projektma.model.ConversionRecord;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.HashMap;

public class FileManager {

    private final Path historyFile;

    private final Gson gson = new GsonBuilder()
            .setPrettyPrinting()
            .create();

    public FileManager() {
        this(Path.of(
                System.getProperty("user.home"),
                ".projektma",
                "history.json"
        ));
    }

    // Konstruktor umożliwiający wskazanie własnej ścieżki pliku.
    public FileManager(Path historyFile) {
        this.historyFile = historyFile;
    }

    public void saveHistory(List<ConversionRecord> history)
            throws IOException {

        Files.createDirectories(historyFile.getParent());

        JsonArray jsonArray = new JsonArray();

        for (ConversionRecord record : history) {

            JsonObject jsonRecord = new JsonObject();

            jsonRecord.addProperty(
                    "date",
                    record.getDate().toString()
            );

            jsonRecord.addProperty(
                    "baseCurrency",
                    record.getBaseCurrency()
            );

            jsonRecord.addProperty(
                    "baseAmount",
                    record.getBaseAmount().toPlainString()
            );

            JsonObject results = new JsonObject();

            for (Map.Entry<String, BigDecimal> entry
                    : record.getResults().entrySet()) {

                results.addProperty(
                        entry.getKey(),
                        entry.getValue().toPlainString()
                );
            }

            jsonRecord.add("results", results);
            jsonArray.add(jsonRecord);
        }

        Files.writeString(
                historyFile,
                gson.toJson(jsonArray),
                StandardCharsets.UTF_8
        );
    }

    public List<ConversionRecord> loadHistory()
            throws IOException {

        List<ConversionRecord> history = new ArrayList<>();

        if (!Files.exists(historyFile)) {
            return history;
        }

        try {
            String content = Files.readString(
                    historyFile,
                    StandardCharsets.UTF_8
            );

            JsonArray jsonArray = JsonParser
                    .parseString(content)
                    .getAsJsonArray();

            for (JsonElement element : jsonArray) {

                JsonObject jsonRecord = element.getAsJsonObject();

                LocalDateTime date = LocalDateTime.parse(
                        jsonRecord.get("date").getAsString()
                );

                String baseCurrency = jsonRecord
                        .get("baseCurrency")
                        .getAsString();

                BigDecimal baseAmount = new BigDecimal(
                        jsonRecord.get("baseAmount").getAsString()
                );

                JsonObject jsonResults = jsonRecord
                        .getAsJsonObject("results");

                Map<String, BigDecimal> results = new HashMap<>();

                for (Map.Entry<String, JsonElement> entry
                        : jsonResults.entrySet()) {

                    results.put(
                            entry.getKey(),
                            new BigDecimal(entry.getValue().getAsString())
                    );
                }

                ConversionRecord record = new ConversionRecord(
                        date,
                        baseCurrency,
                        baseAmount,
                        results
                );

                history.add(record);
            }

        } catch (RuntimeException e) {
            throw new IOException(
                    "Nie udało się odczytać historii przeliczeń.",
                    e
            );
        }

        return history;
    }
}
