package pl.projektma.service;

import pl.projektma.model.Currency;
import pl.projektma.model.ExchangeRate;

import java.util.List;
import java.util.Map;

public interface CurrencyCatalog {

    List<Currency> getCurrencies();

    Currency getCurrencyByCode(String code);

    void updateCurrencies(Map<String, ExchangeRate> rates);
}
