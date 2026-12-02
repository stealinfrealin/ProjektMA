package pl.projektma.api;

import pl.projektma.model.HistoricalRate;

import java.io.IOException;
import java.time.LocalDate;
import java.util.List;

public interface HistoricalRateProvider {

    List<HistoricalRate> fetchRates(
            String currencyCode,
            LocalDate startDate,
            LocalDate endDate
    ) throws IOException, InterruptedException;
}
