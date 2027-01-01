package com.github.jellofish83.fallenworlds.core.util;

import java.math.BigDecimal;
import java.math.RoundingMode;

public class NumberFormatting {
    private NumberFormatting() {}

    // Format a number into a max of 2 decimal points
    public static String format(double value) {
        return format(value, 2);
    }

    public static String format(double value, int decimalPlaces) {
        if(decimalPlaces < 0 || decimalPlaces > 15) {
            throw new IllegalArgumentException("Decimal places must be between 0 and 15");
        }

        // Invalid values are not formatted
        if(!Double.isFinite(value)) {
            return Double.toString(value);
        }

        return BigDecimal.valueOf(value).setScale(decimalPlaces, RoundingMode.HALF_UP).stripTrailingZeros().toPlainString();
    }

    public static String percentage(double fraction) {
        return format(fraction * 100) + "%";
    }
}
