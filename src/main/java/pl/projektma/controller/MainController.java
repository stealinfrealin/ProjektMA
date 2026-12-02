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
import pl.projektma.model.ConversionRecord;
import pl.projektma.service.HistoryService;
import pl.projektma.util.FileManager;
import pl.projektma.service.StatisticsService;

import javafx.animation.PauseTransition;
import javafx.util.Duration;

import java.time.LocalDateTime;
import java.util.LinkedHashMap;

import pl.projektma.api.NbpHistoricalRateClient;
import pl.projektma.service.HistoricalRateService;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.CompletionException;
import java.util.concurrent.atomic.AtomicLong;

import java.math.BigDecimal;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.io.IOException;

import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

public class MainController {

    private final MainView view;

    private final ConversionService conversionService;
    private final CurrencyFormatter formatter;
    private final RefreshService refreshService;
    private CurrencyService currencyService;

    private final HistoryService historyService;
    private final StatisticsService statisticsService;
    private final HistoricalRateService historicalRateService;
    private final AtomicLong historicalRequestId = new AtomicLong();
    private final FileManager fileManager;

    private final PauseTransition historyDelay =
            new PauseTransition(Duration.seconds(1));

    private ConversionRecord pendingRecord;
    private ConversionRecord lastSuccessfulRecord;

    private boolean stopped = false;

    private Map<String, ExchangeRate> rates = Map.of();

    private boolean updatingFields = false;
    private MainView.CurrencyRow activeRow;

    private boolean showingStatistics = false;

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

        this.historyService = new HistoryService();
        this.fileManager = new FileManager();

        loadHistory();

        statisticsService = new StatisticsService(
                historyService.getHistory()
        );

        historicalRateService = new HistoricalRateService(
                new NbpHistoricalRateClient()
        );

        view.getHistoryButton().setOnAction(event ->
                view.showHistory(historyService.getHistory())
        );

        view.getClearHistoryButton().setOnAction(event -> {
            Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
            confirmation.setTitle("Wyczyść historię");
            confirmation.setHeaderText("Czy na pewno chcesz usunąć całą historię?");
            confirmation.setContentText("Tej operacji nie można cofnąć.");

            if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

                // Zachowujemy kopię na wypadek błędu zapisu.
                List<ConversionRecord> previousHistory =
                        new ArrayList<>(historyService.getHistory());

                // Zatrzymujemy oczekujący zapis i usuwamy poprzednią konwersję.
                historyDelay.stop();
                pendingRecord = null;
                lastSuccessfulRecord = null;

                historyService.clearHistory();

                try {
                    fileManager.saveHistory(historyService.getHistory());

                    view.showHistory(historyService.getHistory());
                    view.getStatusLabel().setText("Historia została wyczyszczona.");

                } catch (IOException e) {

                    // Jeśli zapis się nie udał, przywracamy historię w pamięci.
                    for (ConversionRecord record : previousHistory) {
                        historyService.addRecord(record);
                    }

                    view.showHistory(historyService.getHistory());
                    view.getStatusLabel().setText(
                            "Nie udało się wyczyścić historii: " + e.getMessage()
                    );
                }
            }
        });

        view.getStatisticsButton().setOnAction(event -> {
            showingStatistics = true;
            view.showStatistics(statisticsService);
            loadHistoricalRates();
        });

        view.getHistoricalCurrencyBox().valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (showingStatistics) {
                        loadHistoricalRates();
                    }
                }
        );

        view.getHistoricalTargetCurrencyBox().valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (showingStatistics) {
                        loadHistoricalRates();
                    }
                }
        );

        view.getHistoricalRangeBox().valueProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (showingStatistics) {
                        loadHistoricalRates();
                    }
                }
        );

        view.getBackButton().setOnAction(event -> {
            showingStatistics = false;
            view.showConverter();
        });

        for (var button : view.getNumberButtons()) {

            button.setOnAction(event ->
                    handleNumericKey(button.getText())
            );
        }

        historyDelay.setOnFinished(event -> {
            if (pendingRecord != null) {
                historyService.addRecord(pendingRecord);
                pendingRecord = null;

                try {

                    // Zapis całej historii do pliku JSON.
                    fileManager.saveHistory(
                            historyService.getHistory()
                    );

                    view.getStatusLabel().setText(
                            "Historia konwersji została zapisana."
                    );

                } catch (IOException e) {

                    view.getStatusLabel().setText(
                            "Błąd zapisu historii: " + e.getMessage()
                    );

                    System.err.println(
                            "Nie udało się zapisać historii: "
                                    + e.getMessage()
                    );
                }
            }
        });

        startRefreshing();
    }

    private void loadHistory() {

        try {

            List<ConversionRecord> savedHistory =
                    fileManager.loadHistory();

            for (ConversionRecord record : savedHistory) {
                historyService.addRecord(record);
            }

            view.getStatusLabel().setText(
                    "Wczytano historię konwersji: "
                            + savedHistory.size() + " rekordów."
            );

        } catch (IOException e) {

            view.getStatusLabel().setText(
                    "Nie udało się wczytać historii konwersji: "
                            + e.getMessage()
            );
        }
    }

    private void loadHistoricalRates() {

        String baseCurrency =
                view.getHistoricalCurrencyBox().getValue();

        String targetCurrency =
                view.getHistoricalTargetCurrencyBox().getValue();

        String selectedRange =
                view.getHistoricalRangeBox().getValue();

        if (baseCurrency == null
                || targetCurrency == null
                || selectedRange == null) {
            return;
        }

        if (baseCurrency.equals(targetCurrency)) {
            view.showHistoricalError(
                    "Wybierz dwie różne waluty."
            );
            return;
        }

        int days = switch (selectedRange) {
            case "7 dni" -> 7;
            case "30 dni" -> 30;
            case "90 dni" -> 90;
            case "1 rok" -> 365;
            default -> 30;
        };

        long requestId = historicalRequestId.incrementAndGet();

        view.showHistoricalError("Pobieranie danych z NBP...");

        CompletableFuture
                .supplyAsync(() -> {
                    try {
                        return historicalRateService.getHistoricalRates(
                                baseCurrency,
                                targetCurrency,
                                days
                        );
                    } catch (InterruptedException e) {
                        Thread.currentThread().interrupt();
                        throw new CompletionException(e);
                    } catch (IOException e) {
                        throw new CompletionException(e);
                    }
                })
                .whenComplete((historicalRates, error) ->
                        Platform.runLater(() -> {

                            if (requestId != historicalRequestId.get()) {
                                return;
                            }

                            if (error != null) {
                                Throwable cause =
                                        error instanceof CompletionException
                                                && error.getCause() != null
                                                ? error.getCause()
                                                : error;

                                view.showHistoricalError(
                                        "Nie udało się pobrać danych: "
                                                + cause.getMessage()
                                );

                                return;
                            }

                            view.showHistoricalRates(
                                    historicalRates,
                                    baseCurrency,
                                    targetCurrency
                            );
                        })
                );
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

        view.setHistoricalCurrencies(
                currencyService.getCurrencies()
        );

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
                    .setText("");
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

        row.getAmountField().focusedProperty().addListener(
                (observable, oldValue, newValue) -> {
                    if (newValue) {
                        activeRow = row;
                    }
                }
        );

        row.getAmountField()
                .textProperty()
                .addListener((observable, oldValue, newValue) -> {

                    if (!updatingFields) {
                        activeRow = row;
                        recalculateFromRow(row);
                        scheduleHistoryRecord();
                    }
                });

        row.getCurrencyBox().valueProperty().addListener(
                (observable, oldValue, newValue) -> {

                    if (!updatingFields && newValue != null) {
                        activeRow = row;
                        recalculateFromRow(row);
                        scheduleHistoryRecord();
                    }
                }
        );

        row.getRemoveButton().setOnAction(
                event -> removeCurrencyRow(row)
        );
    }

    private void handleNumericKey(String key) {

        if (activeRow == null || !view.getRows().contains(activeRow)) {

            if (view.getRows().isEmpty()) {
                return;
            }

            activeRow = view.getRows().get(0);
        }

        var field = activeRow.getAmountField();

        if (key.equals("⌫")) {

            if (field.getSelection().getLength() > 0) {
                field.replaceSelection("");
            } else if (field.getCaretPosition() > 0) {
                int caret = field.getCaretPosition();

                field.selectRange(caret - 1, caret);
                field.replaceSelection("");
            }

            return;
        }

        if (key.equals(",") && field.getText().contains(",")) {
            return;
        }

        if (key.equals(",") && field.getText().isEmpty()) {
            key = "0,";
        }

        field.replaceSelection(key);
    }

    private void scheduleHistoryRecord() {
        if (lastSuccessfulRecord == null) {
            historyDelay.stop();
            pendingRecord = null;
            return;
        }

        pendingRecord = lastSuccessfulRecord;

        historyDelay.playFromStart();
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

        lastSuccessfulRecord = null;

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

            Map<String, BigDecimal> convertedResults =
                    new LinkedHashMap<>();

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

                convertedResults.put(
                        targetCurrency.getCode(),
                        converted
                );
            }

            if (!convertedResults.isEmpty()) {

                lastSuccessfulRecord = new ConversionRecord(
                        LocalDateTime.now(),
                        sourceCurrency.getCode(),
                        amount,
                        convertedResults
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

        // Pobieramy kod usuwanej waluty.
        Currency currency = row.getSelectedCurrency();

        String currencyCode = currency != null
                ? currency.getCode()
                : "wybraną walutę?";

        Alert confirmation = new Alert(Alert.AlertType.CONFIRMATION);
        confirmation.setTitle("Usuń walutę");
        confirmation.setHeaderText(
                "Czy na pewno chcesz usunąć " + currencyCode + " z konwertera?"
        );
        confirmation.setContentText(
                "Waluta zostanie usunięta z aktualnej listy."
        );

        if (confirmation.showAndWait().orElse(ButtonType.CANCEL) == ButtonType.OK) {

            view.removeCurrencyRow(row);

            view.getStatusLabel().setText(
                    "Usunięto walutę " + currencyCode + " z konwertera."
            );

            recalculateFromAnyRow();
        }
    }


    public void stop() {

        if (stopped) {
            return;
        }

        stopped = true;

        refreshService.stop();

        historyDelay.stop();

        if (pendingRecord != null) {
            historyService.addRecord(pendingRecord);
            pendingRecord = null;
        }

        try {

            fileManager.saveHistory(
                    historyService.getHistory()
            );

        } catch (IOException e) {

            System.err.println(
                    "Nie udało się zapisać historii: "
                            + e.getMessage()
            );
        }
    }
}
