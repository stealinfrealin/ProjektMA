package pl.projektma.util;

import javafx.scene.control.TextFormatter;

import java.util.function.UnaryOperator;

public class AmountTextFormatter {

    private AmountTextFormatter() {
    }

    public static UnaryOperator<TextFormatter.Change> createFilter() {

        return change -> {

            if (!change.isContentChange()) {
                return change;
            }

            String newText = change.getControlNewText();
            int oldCaretPosition = change.getCaretPosition();

            StringBuilder clean = new StringBuilder();

            boolean decimalSeparatorFound = false;
            int decimalDigits = 0;

            for (int i = 0; i < newText.length(); i++) {

                char character = newText.charAt(i);

                // Pomijamy spacje i inne białe znaki
                if (Character.isWhitespace(character)
                        || Character.isSpaceChar(character)) {
                    continue;
                }

                // Przyjmujemy cyfry
                if (Character.isDigit(character)) {

                    if (decimalSeparatorFound) {
                        decimalDigits++;

                        // Maksymalnie dwa miejsca po przecinku
                        if (decimalDigits > 2) {
                            return null;
                        }
                    }

                    clean.append(character);
                    continue;
                }

                // Akceptujemy przecinek lub kropkę
                // jako separator dziesiętny
                if (character == ',' || character == '.') {

                    if (decimalSeparatorFound) {
                        return null;
                    }

                    decimalSeparatorFound = true;
                    clean.append(',');
                    continue;
                }

                // Nie przyjmujemy pozostałych znaków
                return null;
            }

            String cleanedText = clean.toString();

            if (cleanedText.isEmpty()) {
                cleanedText = "";
            }

            int separatorIndex = cleanedText.indexOf(',');

            String integerPart;
            String decimalPart = "";

            if (separatorIndex >= 0) {
                integerPart = cleanedText.substring(0, separatorIndex);
                decimalPart = cleanedText.substring(separatorIndex + 1);
            } else {
                integerPart = cleanedText;
            }

            // Automatyczne grupowanie tysięcy
            StringBuilder formattedInteger = new StringBuilder();

            for (int i = 0; i < integerPart.length(); i++) {

                if (i > 0 && (integerPart.length() - i) % 3 == 0) {
                    formattedInteger.append(' ');
                }

                formattedInteger.append(integerPart.charAt(i));
            }

            String formattedText = formattedInteger.toString();

            if (separatorIndex >= 0) {
                formattedText += "," + decimalPart;
            }

            // Ustalamy, ile istotnych znaków było przed kursorem
            int significantCharactersBeforeCaret = 0;

            for (int i = 0; i < Math.min(oldCaretPosition, newText.length()); i++) {

                char character = newText.charAt(i);

                if (Character.isDigit(character)
                        || character == ','
                        || character == '.') {
                    significantCharactersBeforeCaret++;
                }
            }

            // Odnajdujemy odpowiadającą pozycję w sformatowanym tekście
            int newCaretPosition = 0;
            int countedCharacters = 0;

            while (newCaretPosition < formattedText.length()
                    && countedCharacters < significantCharactersBeforeCaret) {

                char character = formattedText.charAt(newCaretPosition);

                if (Character.isDigit(character) || character == ',') {
                    countedCharacters++;
                }

                newCaretPosition++;
            }

            // Zastępujemy zawartość pola sformatowanym tekstem
            change.setRange(0, change.getControlText().length());
            change.setText(formattedText);
            change.setAnchor(newCaretPosition);
            change.setCaretPosition(newCaretPosition);

            return change;
        };
    }
}
