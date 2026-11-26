package pl.projektma.api;

import pl.projektma.model.ExchangeRate;

import java.io.IOException;
import java.util.Map;

public interface ExchangeRateProvider {

    Map<String, ExchangeRate> fetchRates()
            throws IOException, InterruptedException;
}
