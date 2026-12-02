package pl.projektma.view;

import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.HBox;
import javafx.scene.layout.VBox;
import javafx.scene.control.TextFormatter;
import pl.projektma.util.AmountTextFormatter;
import pl.projektma.model.Currency;

import java.util.ArrayList;
import java.util.List;

import javafx.scene.chart.CategoryAxis;
import javafx.scene.chart.LineChart;
import javafx.scene.chart.NumberAxis;
import javafx.scene.chart.XYChart;

import pl.projektma.model.HistoricalRate;
import java.time.format.DateTimeFormatter;

import pl.projektma.model.ConversionRecord;
import javafx.scene.control.ScrollPane;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;
import java.util.Map;
import java.util.TreeMap;

import javafx.scene.image.Image;
import javafx.scene.image.ImageView;

import org.apache.batik.transcoder.TranscoderInput;
import org.apache.batik.transcoder.TranscoderOutput;
import org.apache.batik.transcoder.image.PNGTranscoder;

import java.io.ByteArrayInputStream;
import java.io.ByteArrayOutputStream;
import java.io.InputStream;

import javafx.scene.control.Separator;

public class MainView {

    private final VBox root;
    private final VBox currencyList;
    private final VBox historyList;
    private final VBox statisticsList;

    private final ComboBox<String> historicalCurrencyBox;
    private final ComboBox<String> historicalTargetCurrencyBox;
    private final ComboBox<String> historicalRangeBox;

    private final Label historicalCurrentLabel;
    private final Label historicalChangeLabel;

    private final LineChart<String, Number> historicalChart;

    private final VBox content;
    private final ScrollPane scrollPane;
    private final HBox bottomBar;

    private final VBox keyboardPanel;
    private final Button keyboardToggleButton;
    private final List<Button> numberButtons = new ArrayList<>();

    private final Button historyButton;
    private final Button statisticsButton;
    private final Button backButton;
    private final Button clearHistoryButton;

    private final Button addButton;
    private final Label statusLabel;
    private final Label updateLabel;
    private final Button themeButton;
    private final Label subtitle;

    private final List<CurrencyRow> rows = new ArrayList<>();

    public MainView() {

        root = new VBox(20);
        root.setPadding(new Insets(25));
        root.setAlignment(Pos.TOP_CENTER);
        root.setPrefWidth(520);
        root.getStyleClass().add("app-root");

        Label title = new Label("ProjektMA");
        title.setStyle(
                "-fx-font-size: 28px;" +
                        "-fx-font-weight: bold;"
        );

        subtitle = new Label("Konwerter walut");
        subtitle.setStyle("-fx-font-size: 17px;");

        currencyList = new VBox(12);

        content = new VBox(20);
        content.setAlignment(Pos.TOP_CENTER);

        scrollPane = new ScrollPane(content);
        scrollPane.setFitToWidth(true);
        scrollPane.setHbarPolicy(
                ScrollPane.ScrollBarPolicy.NEVER
        );
        scrollPane.setVbarPolicy(
                ScrollPane.ScrollBarPolicy.AS_NEEDED
        );
        scrollPane.setPannable(true);

        bottomBar = new HBox(10);
        bottomBar.setAlignment(Pos.CENTER);

        keyboardToggleButton = new Button("⌃");
        keyboardToggleButton.setMaxWidth(Double.MAX_VALUE);
        keyboardToggleButton.setFocusTraversable(false);
        keyboardToggleButton.getStyleClass().add("keyboard-toggle-button");

        keyboardPanel = new VBox(8);
        keyboardPanel.setPadding(new Insets(12));
        keyboardPanel.setAlignment(Pos.CENTER);
        keyboardPanel.getStyleClass().add("keyboard-panel");

        String[][] keys = {
                {"7", "8", "9"},
                {"4", "5", "6"},
                {"1", "2", "3"},
                {",", "0", "⌫"}
        };

        for (String[] keyRow : keys) {

            HBox row = new HBox(8);
            row.setAlignment(Pos.CENTER);

            for (String key : keyRow) {

                Button keyButton = new Button(key);
                keyButton.setMaxWidth(Double.MAX_VALUE);
                keyButton.setMaxHeight(Double.MAX_VALUE);
                keyButton.setFocusTraversable(false);
                keyButton.getStyleClass().add("number-button");

                HBox.setHgrow(
                        keyButton,
                        javafx.scene.layout.Priority.ALWAYS
                );

                numberButtons.add(keyButton);
                row.getChildren().add(keyButton);
            }

            keyboardPanel.getChildren().add(row);
        }

        keyboardPanel.setVisible(false);
        keyboardPanel.setManaged(false);

        historyList = new VBox(12);

        statisticsList = new VBox(15);
        statisticsList.setAlignment(Pos.TOP_CENTER);

        historicalCurrencyBox = new ComboBox<>();
        historicalCurrencyBox.setPromptText("Wybierz walutę");
        historicalTargetCurrencyBox = new ComboBox<>();
        historicalTargetCurrencyBox.setPromptText("Wybierz drugą walutę");

        historicalRangeBox = new ComboBox<>();
        historicalRangeBox.getItems().addAll(
                "7 dni",
                "30 dni",
                "90 dni",
                "1 rok"
        );
        historicalRangeBox.setValue("30 dni");

        historicalCurrentLabel = new Label(
                "Ostatni kurs: oczekiwanie na dane"
        );

        historicalChangeLabel = new Label(
                "Zmiana kursu: oczekiwanie na dane"
        );

        CategoryAxis historicalXAxis = new CategoryAxis();
        NumberAxis historicalYAxis = new NumberAxis();

        historicalXAxis.setLabel("Data");
        historicalYAxis.setLabel("Kurs wymiany");

        historicalChart = new LineChart<>(
                historicalXAxis,
                historicalYAxis
        );

        historicalChart.setTitle("Historyczny kurs waluty NBP");
        historicalChart.setLegendVisible(false);
        historicalChart.setAnimated(false);
        historicalChart.setCreateSymbols(true);
        historicalChart.setPrefHeight(300);

        historyButton = new Button("Historia konwersji");
        historyButton.setMaxWidth(Double.MAX_VALUE);

        clearHistoryButton = new Button("Wyczyść historię");

        statisticsButton = new Button("Statystyki");
        statisticsButton.setMaxWidth(Double.MAX_VALUE);

        backButton = new Button("← Wróć do konwertera");
        backButton.setMaxWidth(Double.MAX_VALUE);

        addButton = new Button("+ Dodaj walutę");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.getStyleClass().add("add-button");

        themeButton = new Button("🌙 Tryb ciemny");
        themeButton.setMaxWidth(Double.MAX_VALUE);

        updateLabel = new Label("Oczekiwanie na kursy NBP...");
        updateLabel.getStyleClass().add("update-label");

        statusLabel = new Label("Uruchamianie aplikacji...");
        statusLabel.getStyleClass().add("status-label");

        content.getChildren().addAll(
                currencyList,
                historyList,
                statisticsList,
                updateLabel,
                statusLabel
        );

        bottomBar.getChildren().addAll(
                addButton,
                historyButton,
                statisticsButton,
                backButton,
                themeButton
        );

        keyboardToggleButton.setOnAction(event -> {

            boolean showKeyboard = !keyboardPanel.isVisible();

            keyboardPanel.setVisible(showKeyboard);
            keyboardPanel.setManaged(showKeyboard);

            keyboardToggleButton.setText(
                    showKeyboard ? "⌄" : "⌃"
            );
        });

        addButton.setMaxWidth(Double.MAX_VALUE);
        historyButton.setMaxWidth(Double.MAX_VALUE);
        backButton.setMaxWidth(Double.MAX_VALUE);
        themeButton.setMaxWidth(Double.MAX_VALUE);

        HBox.setHgrow(addButton, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(historyButton, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(statisticsButton, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(backButton, javafx.scene.layout.Priority.ALWAYS);
        HBox.setHgrow(themeButton, javafx.scene.layout.Priority.ALWAYS);
        VBox.setVgrow(scrollPane, javafx.scene.layout.Priority.ALWAYS);

        root.getChildren().addAll(
                title,
                subtitle,
                scrollPane,
                keyboardPanel,
                keyboardToggleButton,
                bottomBar
        );

        historyList.setVisible(false);
        historyList.setManaged(false);

        statisticsList.setVisible(false);
        statisticsList.setManaged(false);

        backButton.setVisible(false);
        backButton.setManaged(false);
    }

    public CurrencyRow addCurrencyRow(Currency currency) {

        CurrencyRow currencyRow = new CurrencyRow(currency);

        rows.add(currencyRow);
        currencyList.getChildren().add(currencyRow.getRoot());

        return currencyRow;
    }

    public void setCurrencies(List<Currency> currencies) {

        for (CurrencyRow row : rows) {

            String selectedCode = row.getCurrencyBox()
                    .getValue() == null
                    ? null
                    : row.getCurrencyBox().getValue().getCode();

            row.getCurrencyBox().getItems().setAll(currencies);

            if (selectedCode != null) {
                for (Currency currency : currencies) {
                    if (currency.getCode().equals(selectedCode)) {
                        row.getCurrencyBox().setValue(currency);
                        break;
                    }
                }
            }
        }
    }

    public void showHistory(List<ConversionRecord> history) {

        keyboardPanel.setVisible(false);
        keyboardPanel.setManaged(false);

        keyboardToggleButton.setText("Pokaż klawiaturę");

        subtitle.setText("Historia");
        historyList.getChildren().clear();
        historyList.getChildren().add(clearHistoryButton);

        if (history == null || history.isEmpty()) {

            Label emptyLabel = new Label(
                    "Nie masz jeszcze zapisanych konwersji."
            );

            historyList.getChildren().add(emptyLabel);

        } else {

            DateTimeFormatter dateFormatter =
                    DateTimeFormatter.ofPattern("dd.MM.yyyy HH:mm:ss");

            for (int i = history.size() - 1; i >= 0; i--) {

                ConversionRecord record = history.get(i);

                VBox recordBox = new VBox(8);
                recordBox.setPadding(new Insets(12));
                recordBox.getStyleClass().add("currency-row");

                Label dateLabel = new Label(
                        record.getDate().format(dateFormatter)
                );

                dateLabel.setStyle("-fx-font-weight: bold;");

                Label baseLabel = new Label(
                        "Kwota początkowa: "
                                + formatHistoryAmount(record.getBaseAmount())
                                + " "
                                + record.getBaseCurrency()
                );

                recordBox.getChildren().addAll(dateLabel, baseLabel);

                Map<String, BigDecimal> sortedResults =
                        new TreeMap<>(record.getResults());

                for (Map.Entry<String, BigDecimal> entry
                        : sortedResults.entrySet()) {

                    Label resultLabel = new Label(
                            entry.getKey() + ": "
                                    + formatHistoryAmount(entry.getValue())
                    );

                    recordBox.getChildren().add(resultLabel);
                }

                historyList.getChildren().add(recordBox);
            }
        }

        currencyList.setVisible(false);
        currencyList.setManaged(false);

        addButton.setVisible(false);
        addButton.setManaged(false);

        historyButton.setVisible(false);
        historyButton.setManaged(false);

        historyList.setVisible(true);
        historyList.setManaged(true);

        backButton.setVisible(true);
        backButton.setManaged(true);

        keyboardToggleButton.setVisible(false);
        keyboardToggleButton.setManaged(false);
    }

    private String formatHistoryAmount(BigDecimal amount) {

        DecimalFormatSymbols symbols =
                DecimalFormatSymbols.getInstance(
                        Locale.forLanguageTag("pl-PL")
                );

        DecimalFormat decimalFormat =
                new DecimalFormat("#,##0.00", symbols);

        decimalFormat.setRoundingMode(
                java.math.RoundingMode.HALF_UP
        );

        return decimalFormat.format(amount);
    }

    public void showHistoricalRates(
            List<HistoricalRate> rates,
            String baseCurrency,
            String targetCurrency
    ) {

        historicalChart.getData().clear();

        historicalChart.setTitle(
                "Kurs " + baseCurrency + "/" + targetCurrency
        );

        if (rates == null || rates.isEmpty()) {
            historicalCurrentLabel.setText("Ostatni kurs: brak danych");
            historicalChangeLabel.setText("Zmiana kursu: brak danych");
            return;
        }

        XYChart.Series<String, Number> series =
                new XYChart.Series<>();

        DateTimeFormatter formatter =
                DateTimeFormatter.ofPattern("dd.MM.yy");

        for (HistoricalRate rate : rates) {
            series.getData().add(
                    new XYChart.Data<>(
                            rate.getDate().format(formatter),
                            rate.getRate().doubleValue()
                    )
            );
        }

        historicalChart.getData().add(series);

        HistoricalRate first = rates.get(0);
        HistoricalRate last = rates.get(rates.size() - 1);

        BigDecimal change = last.getRate().subtract(first.getRate());

        DecimalFormatSymbols symbols =
                DecimalFormatSymbols.getInstance(
                        Locale.forLanguageTag("pl-PL")
                );

        DecimalFormat decimalFormat =
                new DecimalFormat("#,##0.0000", symbols);

        historicalCurrentLabel.setText(
                "Ostatni kurs " + baseCurrency + "/" + targetCurrency
                        + ": " + decimalFormat.format(last.getRate())
        );

        String sign = change.compareTo(BigDecimal.ZERO) > 0 ? "+" : "";

        historicalChangeLabel.setText(
                "Zmiana w okresie: " + sign
                        + decimalFormat.format(change)
        );
    }

    public void showStatistics(pl.projektma.service.StatisticsService statisticsService)
    {
        keyboardPanel.setVisible(false);
        keyboardPanel.setManaged(false);

        keyboardToggleButton.setText("Pokaż klawiaturę");

        subtitle.setText("Statystyki");

        statisticsList.getChildren().clear();

        Label totalLabel = new Label(
                "Wszystkie konwersje: "
                        + statisticsService.getTotalConversions()
        );

        Label weeklyLabel = new Label(
                "Konwersje z ostatnich 7 dni: "
                        + statisticsService.getConversionsLast7Days()
        );

        Label currencyLabel = new Label(
                "Najczęściej używana waluta: "
                        + statisticsService.getMostUsedCurrency()
        );

        Label firstDateLabel = new Label(
                "Pierwsza konwersja: "
                        + statisticsService.getFirstConversionDate()
        );

        Label lastDateLabel = new Label(
                "Ostatnia konwersja: "
                        + statisticsService.getLastConversionDate()
        );

        for (Label label : List.of(
                totalLabel,
                weeklyLabel,
                currencyLabel,
                firstDateLabel,
                lastDateLabel
        )) {
            label.setStyle("-fx-font-size: 14px;");
        }

        javafx.scene.chart.CategoryAxis xAxis =
                new javafx.scene.chart.CategoryAxis();

        javafx.scene.chart.NumberAxis yAxis =
                new javafx.scene.chart.NumberAxis();

        xAxis.setLabel("Data");
        yAxis.setLabel("Liczba konwersji");

        javafx.scene.chart.LineChart<String, Number> chart =
                new javafx.scene.chart.LineChart<>(xAxis, yAxis);

        chart.setTitle("Aktywność konwersji");
        chart.setLegendVisible(false);
        chart.setAnimated(false);
        chart.setCreateSymbols(true);
        chart.setPrefHeight(300);

        javafx.scene.chart.XYChart.Series<String, Number> series =
                new javafx.scene.chart.XYChart.Series<>();

        statisticsService.getDailyConversions()
                .entrySet()
                .stream()
                .sorted(Map.Entry.comparingByKey())
                .skip(Math.max(
                        0,
                        statisticsService.getDailyConversions().size() - 7
                ))
                .forEach(entry -> series.getData().add(
                        new javafx.scene.chart.XYChart.Data<>(
                                entry.getKey().toString(),
                                entry.getValue()
                        )
                ));

        chart.getData().add(series);

        HBox historicalControls = new HBox(10);
        historicalControls.setAlignment(Pos.CENTER);

        historicalControls.getChildren().addAll(
                historicalCurrencyBox,
                historicalTargetCurrencyBox,
                historicalRangeBox
        );

        Separator separator = new Separator();
        separator.setMaxWidth(Double.MAX_VALUE);

        statisticsList.getChildren().addAll(
                new Label("Historia kursu waluty"),
                historicalControls,
                historicalChart,
                historicalCurrentLabel,
                historicalChangeLabel,

                separator,

                totalLabel,
                weeklyLabel,
                currencyLabel,
                firstDateLabel,
                lastDateLabel,
                chart
        );

        currencyList.setVisible(false);
        currencyList.setManaged(false);

        historyList.setVisible(false);
        historyList.setManaged(false);

        statisticsList.setVisible(true);
        statisticsList.setManaged(true);

        addButton.setVisible(false);
        addButton.setManaged(false);

        historyButton.setVisible(false);
        historyButton.setManaged(false);

        keyboardToggleButton.setVisible(false);
        keyboardToggleButton.setManaged(false);

        statisticsButton.setVisible(false);
        statisticsButton.setManaged(false);

        backButton.setVisible(true);
        backButton.setManaged(true);
    }


    public void showConverter() {
        subtitle.setText("Konwerter walut");
        keyboardPanel.setVisible(false);
        keyboardPanel.setManaged(false);

        keyboardToggleButton.setText("⌃");

        currencyList.setVisible(true);
        currencyList.setManaged(true);

        addButton.setVisible(true);
        addButton.setManaged(true);

        historyButton.setVisible(true);
        historyButton.setManaged(true);

        statisticsButton.setVisible(true);
        statisticsButton.setManaged(true);

        historyList.setVisible(false);
        historyList.setManaged(false);

        statisticsList.setVisible(false);
        statisticsList.setManaged(false);

        backButton.setVisible(false);
        backButton.setManaged(false);

        keyboardToggleButton.setVisible(true);
        keyboardToggleButton.setManaged(true);
    }

    public List<Button> getNumberButtons() {
        return numberButtons;
    }

    public List<CurrencyRow> getRows() {
        return rows;
    }

    public Button getAddButton() {
        return addButton;
    }

    public Button getHistoryButton() {
        return historyButton;
    }

    public Button getClearHistoryButton() {
        return clearHistoryButton;
    }

    public Button getStatisticsButton() {
        return statisticsButton;
    }

    public ComboBox<String> getHistoricalCurrencyBox() {
        return historicalCurrencyBox;
    }

    public ComboBox<String> getHistoricalTargetCurrencyBox() {
        return historicalTargetCurrencyBox;
    }

    public ComboBox<String> getHistoricalRangeBox() {
        return historicalRangeBox;
    }

    public void setHistoricalCurrencies(List<Currency> currencies) {

        String selectedBase = historicalCurrencyBox.getValue();
        String selectedTarget = historicalTargetCurrencyBox.getValue();

        List<String> codes = new ArrayList<>();

        for (Currency currency : currencies) {
            codes.add(currency.getCode());
        }

        historicalCurrencyBox.getItems().setAll(codes);
        historicalTargetCurrencyBox.getItems().setAll(codes);

        if (selectedBase != null && codes.contains(selectedBase)) {
            historicalCurrencyBox.setValue(selectedBase);
        } else if (codes.contains("EUR")) {
            historicalCurrencyBox.setValue("EUR");
        } else if (!codes.isEmpty()) {
            historicalCurrencyBox.setValue(codes.get(0));
        }

        if (selectedTarget != null && codes.contains(selectedTarget)) {
            historicalTargetCurrencyBox.setValue(selectedTarget);
        } else if (codes.contains("USD")
                && !"USD".equals(historicalCurrencyBox.getValue())) {
            historicalTargetCurrencyBox.setValue("USD");
        } else {
            for (String code : codes) {
                if (!code.equals(historicalCurrencyBox.getValue())) {
                    historicalTargetCurrencyBox.setValue(code);
                    break;
                }
            }
        }
    }

    public void showHistoricalError(String message) {
        historicalChart.getData().clear();
        historicalCurrentLabel.setText(message);
        historicalChangeLabel.setText("");
    }

    public Button getBackButton() {
        return backButton;
    }

    public Button getThemeButton() {
        return themeButton;
    }

    public Label getStatusLabel() {
        return statusLabel;
    }

    public Label getUpdateLabel() {
        return updateLabel;
    }

    public VBox getRoot() {
        return root;
    }

    public void removeCurrencyRow(CurrencyRow row) {

        rows.remove(row);
        currencyList.getChildren().remove(row.getRoot());
    }

    private static Image loadFlag(String resourcePath) {

        if (resourcePath == null || resourcePath.isBlank()) {
            return null;
        }

        try (
                InputStream input = MainView.class.getResourceAsStream(resourcePath);
                ByteArrayOutputStream output = new ByteArrayOutputStream()
        ) {

            if (input == null) {
                System.err.println("Nie znaleziono flagi: " + resourcePath);
                return null;
            }

            PNGTranscoder transcoder = new PNGTranscoder();

            transcoder.transcode(
                    new TranscoderInput(input),
                    new TranscoderOutput(output)
            );

            return new Image(
                    new ByteArrayInputStream(output.toByteArray())
            );

        } catch (Exception e) {
            System.err.println(
                    "Nie udało się wczytać flagi: " + resourcePath
            );
            e.printStackTrace();
            return null;
        }
    }

    public static class CurrencyRow {

        private final HBox root;
        private final ImageView flagImageView;
        private final ComboBox<Currency> currencyBox;
        private final TextField amountField;
        private final Button removeButton;

        public CurrencyRow(Currency currency) {

            root = new HBox(12);
            root.setAlignment(Pos.CENTER_LEFT);
            root.setPadding(new Insets(12));

            root.getStyleClass().add("currency-row");

            flagImageView = new ImageView(
                    loadFlag(currency.getFlag())
            );

            flagImageView.setFitWidth(36);
            flagImageView.setFitHeight(24);
            flagImageView.setPreserveRatio(true);
            flagImageView.setSmooth(true);

            currencyBox = new ComboBox<>();
            currencyBox.getItems().add(currency);
            currencyBox.setValue(currency);
            currencyBox.setPrefWidth(210);
            currencyBox.valueProperty().addListener(
                    (observable, oldCurrency, newCurrency) -> {

                        if (newCurrency != null) {
                            flagImageView.setImage(
                                    loadFlag(newCurrency.getFlag())
                            );
                        }
                    }
            );

            amountField = new TextField();
            amountField.setPromptText("0,00");
            amountField.setPrefWidth(140);
            amountField.setAlignment(Pos.CENTER_RIGHT);

            amountField.setTextFormatter(
                    new TextFormatter<>(
                            AmountTextFormatter.createFilter()
                    )
            );

            removeButton = new Button("×");

            removeButton.setStyle(
                    "-fx-font-size: 18px;" +
                            "-fx-font-weight: bold;" +
                            "-fx-text-fill: #D64545;" +
                            "-fx-background-color: transparent;" +
                            "-fx-cursor: hand;"
            );

            removeButton.setPrefWidth(35);
            removeButton.setFocusTraversable(false);

            root.getChildren().addAll(
                    flagImageView,
                    currencyBox,
                    amountField,
                    removeButton
            );
        }

        public Currency getSelectedCurrency() {
            return currencyBox.getValue();
        }

        public HBox getRoot() {
            return root;
        }

        public ComboBox<Currency> getCurrencyBox() {
            return currencyBox;
        }

        public TextField getAmountField() {
            return amountField;
        }

        public Button getRemoveButton() {
            return removeButton;
        }
    }
}
