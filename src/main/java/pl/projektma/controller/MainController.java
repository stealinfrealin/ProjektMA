package pl.projektma.controller;

import javafx.application.Platform;

import pl.projektma.api.NbpApiClient;
import pl.projektma.model.Currency;
import pl.projektma.model.ExchangeRate;
import pl.projektma.service.ConversionService;
import pl.projektma.service.CurrencyService;
import pl.projektma.service.RefreshService;
import pl.projektma.util.CurrencyFormatter;
import pl.projektma.view.MainView;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.io.IOException;

public class MainController {

    private final MainView view;

    private final ConversionService conversionService;
    private final CurrencyFormatter formatter;
    private final RefreshService refreshService;
    private CurrencyService currencyService;

    private Map<String, ExchangeRate> rates = Map.of();

    private boolean updatingFields = false;
    private MainView.CurrencyRow activeRow;

    private static final String[] INITIAL_CURRENCIES = {
            "PLN", "EUR", "USD", "GBP", "CHF"
    };

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

    public MainController(MainView view) {

        this.view = view;

        this.conversionService = new ConversionService();
        this.formatter = new CurrencyFormatter();

        this.refreshService = new RefreshService(
                new NbpApiClient()
        );

        view.getAddButton().setOnAction(
                event -> addCurrency()
        );

        startRefreshing();
    }

    private void startRefreshing() {

        view.getStatusLabel().setText(
                "Pobieranie kursów z NBP..."
        );

        refreshService.start(

                newRates -> Platform.runLater(
                        () -> handleSuccessfulRefresh(newRates)
                ),

                error -> Platform.runLater(
                        () -> handleRefreshError(error)
                )
        );
    }

    private void handleSuccessfulRefresh(
            Map<String, ExchangeRate> newRates) {

        rates = newRates;

        if (currencyService == null) {

            currencyService = new CurrencyService(rates);

            initializeCurrencies();

        } else {

            updatingFields = true;

            try {
                currencyService.updateCurrencies(rates);

                view.setCurrencies(
                        currencyService.getCurrencies()
                );

            } finally {
                updatingFields = false;
            }
        }

        view.getUpdateLabel().setText(
                "Ostatnia aktualizacja: "
                        + refreshService.getLastSuccessfulUpdate()
                        .format(DATE_FORMAT)
        );

        view.getStatusLabel().setText(
                "Kursy walut zostały pobrane poprawnie."
        );

        if (activeRow != null && view.getRows().contains(activeRow)) {
            recalculateFromRow(activeRow);
        } else {
            recalculateFromAnyRow();
        }
    }

    private void handleRefreshError(Exception error) {

        String message;

        if (!rates.isEmpty()) {

            message = "Nie udało się odświeżyć kursów NBP. "
                    + "Używam ostatnich poprawnie pobranych kursów.";

        } else if (error instanceof IOException
                || error instanceof InterruptedException) {

            message = "Brak połączenia z NBP. "
                    + "Przeliczanie będzie dostępne po pobraniu kursów.";

        } else {

            message = "Wystąpił błąd podczas pobierania kursów.";

            if (error.getMessage() != null
                    && !error.getMessage().isBlank()) {
                message += " Szczegóły: " + error.getMessage();
            }
        }

        view.getStatusLabel().setText(message);
    }

    private void initializeCurrencies() {

        List<Currency> availableCurrencies =
                currencyService.getCurrencies();

        for (String code : INITIAL_CURRENCIES) {

            Currency currency =
                    currencyService.getCurrencyByCode(code);

            if (currency != null) {

                MainView.CurrencyRow row =
                        view.addCurrencyRow(currency);

                attachRowListeners(row);
            }
        }
        view.setCurrencies(availableCurrencies);

        if (!view.getRows().isEmpty()) {

            view.getRows().get(0)
                    .getAmountField()
                    .setText("100,00");
        }
    }

    private void addCurrency() {

        if (currencyService == null) {

            view.getStatusLabel().setText(
                    "Poczekaj na pobranie kursów walut."
            );

            return;
        }

        List<String> selectedCodes = new ArrayList<>();

        for (MainView.CurrencyRow row : view.getRows()) {

            Currency selected =
                    row.getCurrencyBox().getValue();

            if (selected != null) {
                selectedCodes.add(selected.getCode());
            }
        }

        for (Currency currency : currencyService.getCurrencies()) {

            if (!selectedCodes.contains(currency.getCode())) {

                MainView.CurrencyRow row =
                        view.addCurrencyRow(currency);

                row.getCurrencyBox().getItems().setAll(
                        currencyService.getCurrencies()
                );

                row.getCurrencyBox().setValue(currency);

                attachRowListeners(row);

                view.getStatusLabel().setText(
                        "Dodano walutę: " + currency.getCode()
                );

                recalculateFromAnyRow();

                return;
            }
        }

        view.getStatusLabel().setText(
                "Wszystkie dostępne waluty są już dodane."
        );
    }

    private void attachRowListeners(
            MainView.CurrencyRow row) {

        row.getAmountField()
                .textProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (!updatingFields) {
                        activeRow = row;
                        recalculateFromRow(row);
                    }
                });

        row.getCurrencyBox().valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (!updatingFields && newValue != null) {
                        activeRow = row;
                        recalculateFromRow(row);
                    }
                }
        );

        row.getRemoveButton().setOnAction(
                event -> removeCurrencyRow(row)
        );
    }

    private void recalculateFromAnyRow() {

        for (MainView.CurrencyRow row : view.getRows()) {

            String text = row.getAmountField().getText();

            if (text != null && !text.isBlank()) {

                activeRow = row;
                recalculateFromRow(row);
                return;
            }
        }
    }

    private void recalculateFromRow(
            MainView.CurrencyRow sourceRow) {

        if (rates.isEmpty()) {
            return;
        }

        String amountText =
                sourceRow.getAmountField().getText();

        if (amountText == null || amountText.isBlank()) {

            clearOtherFields(sourceRow);
            return;
        }

        try {

            String normalized = amountText
                    .replaceAll("[\\s\\u00A0\\u202F]", "")
                    .replace(",", ".");

            BigDecimal amount = new BigDecimal(normalized);

            Currency sourceCurrency =
                    sourceRow.getCurrencyBox().getValue();

            if (sourceCurrency == null) {
                return;
            }

            updatingFields = true;

            for (MainView.CurrencyRow targetRow : view.getRows()) {

                if (targetRow == sourceRow) {
                    continue;
                }

                Currency targetCurrency =
                        targetRow.getCurrencyBox().getValue();

                if (targetCurrency == null) {
                    continue;
                }

                BigDecimal converted =
                        conversionService.convert(
                                amount,
                                sourceCurrency.getCode(),
                                targetCurrency.getCode(),
                                rates
                        );

                targetRow.getAmountField().setText(
                        formatter.formatAmount(converted)
                );
            }

            view.getStatusLabel().setText(
                    "Przeliczono waluty poprawnie."
            );

        } catch (NumberFormatException e) {

            view.getStatusLabel().setText(
                    "Wprowadź poprawną kwotę."
            );

        } catch (IllegalArgumentException | ArithmeticException e) {

            view.getStatusLabel().setText(
                    "Nie można przeliczyć kwoty: "
                            + e.getMessage()
            );

        } finally {

            updatingFields = false;
        }
    }

    private void clearOtherFields(
            MainView.CurrencyRow sourceRow) {

        updatingFields = true;

        try {

            for (MainView.CurrencyRow row : view.getRows()) {

                if (row != sourceRow) {
                    row.getAmountField().clear();
                }
            }

        } finally {

            updatingFields = false;
        }
    }

    private void removeCurrencyRow(
            MainView.CurrencyRow row) {

        if (view.getRows().size() <= 1) {

            view.getStatusLabel().setText(
                    "Musi pozostać przynajmniej jedna waluta."
            );

            return;
        }

        view.removeCurrencyRow(row);

        view.getStatusLabel().setText(
                "Usunięto walutę z konwertera."
        );

        recalculateFromAnyRow();
    }

    public void stop() {
        refreshService.stop();
    }
}
