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

public class MainView {

    private final VBox root;
    private final VBox currencyList;

    private final Button addButton;
    private final Label statusLabel;
    private final Label updateLabel;
    private final Button themeButton;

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

        Label subtitle = new Label("Konwerter walut");
        subtitle.setStyle("-fx-font-size: 17px;");

        currencyList = new VBox(12);

        addButton = new Button("+ Dodaj walutę");
        addButton.setMaxWidth(Double.MAX_VALUE);
        addButton.getStyleClass().add("add-button");

        themeButton = new Button("🌙 Tryb ciemny");
        themeButton.setMaxWidth(Double.MAX_VALUE);

        updateLabel = new Label("Oczekiwanie na kursy NBP...");
        updateLabel.getStyleClass().add("update-label");

        statusLabel = new Label("Uruchamianie aplikacji...");
        statusLabel.getStyleClass().add("status-label");

        root.getChildren().addAll(
                title,
                subtitle,
                currencyList,
                addButton,
                themeButton,
                updateLabel,
                statusLabel
        );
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

    public List<CurrencyRow> getRows() {
        return rows;
    }

    public Button getAddButton() {
        return addButton;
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

    public static class CurrencyRow {

        private final HBox root;
        private final Label flagLabel;
        private final ComboBox<Currency> currencyBox;
        private final TextField amountField;
        private final Button removeButton;

        public CurrencyRow(Currency currency) {

            root = new HBox(12);
            root.setAlignment(Pos.CENTER_LEFT);
            root.setPadding(new Insets(12));

            root.getStyleClass().add("currency-row");

            flagLabel = new Label(
                    currency.getFlag()
            );

            flagLabel.setStyle("-fx-font-size: 24px;");

            currencyBox = new ComboBox<>();
            currencyBox.getItems().add(currency);
            currencyBox.setValue(currency);
            currencyBox.setPrefWidth(210);
            currencyBox.valueProperty().addListener(
                    (observable, oldCurrency, newCurrency) -> {

                        if (newCurrency != null) {
                            flagLabel.setText(newCurrency.getFlag());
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
                    flagLabel,
                    currencyBox,
                    amountField,
                    removeButton
            );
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
