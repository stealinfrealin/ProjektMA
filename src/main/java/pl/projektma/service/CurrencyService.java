package pl.projektma.service;

import pl.projektma.model.Currency;
import pl.projektma.model.NbpCurrency;
import pl.projektma.model.ExchangeRate;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import java.util.Map;

public class CurrencyService implements CurrencyCatalog {

    private final List<Currency> currencies = new ArrayList<>();

    public CurrencyService(Map<String, ExchangeRate> rates) {
        updateCurrencies(rates);
    }

    @Override
    public void updateCurrencies(Map<String, ExchangeRate> rates) {

        if (rates == null || rates.isEmpty()) {
            throw new IllegalArgumentException(
                    "Lista kursów walut nie może być pusta."
            );
        }

        currencies.clear();

        for (ExchangeRate rate : rates.values()) {

            if (rate == null) {
                continue;
            }

            String code = rate.getCurrencyCode();
            String name = rate.getCurrencyName();

            if (code == null || code.isBlank()
                    || name == null || name.isBlank()) {
                continue;
            }

            // Pomijamy XDR na liście walut dostępnych w GUI
            if ("XDR".equalsIgnoreCase(code)) {
                continue;
            }

            String flag = getFlagByCode(code);

            currencies.add(
                    new NbpCurrency(
                            code,
                            name,
                            flag,
                            "A"
                    )
            );
        }

        currencies.sort(
                Comparator.comparing(Currency::getCode)
        );
    }

    @Override
    public List<Currency> getCurrencies() {
        return List.copyOf(currencies);
    }

    @Override
    public Currency getCurrencyByCode(String code) {

        if (code == null || code.isBlank()) {
            return null;
        }

        String normalizedCode = code.toUpperCase(Locale.ROOT);

        return currencies.stream()
                .filter(currency ->
                        currency.getCode().equals(normalizedCode))
                .findFirst()
                .orElse(null);
    }

    private String getFlagByCode(String code) {

        return switch (code.toUpperCase(Locale.ROOT)) {

            case "PLN" -> "🇵🇱";
            case "EUR" -> "🇪🇺";
            case "USD" -> "🇺🇸";
            case "GBP" -> "🇬🇧";
            case "CHF" -> "🇨🇭";
            case "CZK" -> "🇨🇿";
            case "JPY" -> "🇯🇵";
            case "CAD" -> "🇨🇦";
            case "AUD" -> "🇦🇺";
            case "SEK" -> "🇸🇪";
            case "NOK" -> "🇳🇴";
            case "DKK" -> "🇩🇰";
            case "HUF" -> "🇭🇺";
            case "RON" -> "🇷🇴";
            case "TRY" -> "🇹🇷";
            case "UAH" -> "🇺🇦";
            case "CNY" -> "🇨🇳";
            case "INR" -> "🇮🇳";
            case "BRL" -> "🇧🇷";
            case "MXN" -> "🇲🇽";
            case "ZAR" -> "🇿🇦";
            case "KRW" -> "🇰🇷";
            case "SGD" -> "🇸🇬";
            case "HKD" -> "🇭🇰";
            case "NZD" -> "🇳🇿";
            case "ILS" -> "🇮🇱";
            case "THB" -> "🇹🇭";
            case "PHP" -> "🇵🇭";
            case "MYR" -> "🇲🇾";
            case "IDR" -> "🇮🇩";
            case "ISK" -> "🇮🇸";
            case "CLP" -> "🇨🇱";

            default -> "?";
        };
    }
}
