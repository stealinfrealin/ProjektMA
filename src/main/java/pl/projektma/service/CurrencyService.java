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

            case "PLN" -> "/images/poland.svg";
            case "EUR" -> "/images/europe.svg";
            case "USD" -> "/images/united-states.svg";
            case "GBP" -> "/images/united-kingdom.svg";
            case "CHF" -> "/images/switzerland.svg";
            case "CZK" -> "/images/czechia.svg";
            case "JPY" -> "/images/japan.svg";
            case "CAD" -> "/images/canada.svg";
            case "AUD" -> "/images/australia.svg";
            case "SEK" -> "/images/sweden.svg";
            case "NOK" -> "/images/norway.svg";
            case "DKK" -> "/images/denmark.svg";
            case "HUF" -> "/images/hungary.svg";
            case "RON" -> "/images/romania.svg";
            case "TRY" -> "/images/turkey.svg";
            case "UAH" -> "/images/ukraine.svg";
            case "CNY" -> "/images/china.svg";
            case "INR" -> "/images/india.svg";
            case "BRL" -> "/images/brazil.svg";
            case "MXN" -> "/images/mexico.svg";
            case "ZAR" -> "/images/south-africa.svg";
            case "KRW" -> "/images/south-korea.svg";
            case "SGD" -> "/images/singapore.svg";
            case "HKD" -> "/images/hong-kong.svg";
            case "NZD" -> "/images/new-zealand.svg";
            case "ILS" -> "/images/israel.svg";
            case "THB" -> "/images/thailand.svg";
            case "PHP" -> "/images/philippines.svg";
            case "MYR" -> "/images/malaysia.svg";
            case "IDR" -> "/images/indonesia.svg";
            case "ISK" -> "/images/iceland.svg";
            case "CLP" -> "/images/chile.svg";

            default -> "?";
        };
    }
}
