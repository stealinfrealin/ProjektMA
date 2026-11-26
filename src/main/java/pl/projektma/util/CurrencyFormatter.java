package pl.projektma.util;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

public class CurrencyFormatter {

    private static final Locale POLISH_LOCALE =
            Locale.forLanguageTag("pl-PL");

    public String formatAmount(BigDecimal amount) {

        if (amount == null) {
            return "";
        }

        DecimalFormatSymbols symbols =
                DecimalFormatSymbols.getInstance(POLISH_LOCALE);

        DecimalFormat formatter =
                new DecimalFormat("#,##0.00", symbols);

        formatter.setRoundingMode(RoundingMode.HALF_UP);

        return formatter.format(amount);
    }
}
