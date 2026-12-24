package com.devdhia.unitconverter;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.OptionalDouble;

/** Conversion, parsing and formatting rules. Contains no JavaFX code. */
public final class Converter {

    private Converter() {
    }

    public static double convert(double value, Unit from, Unit to) {
        return from.equals(to) ? value : to.fromBase(from.toBase(value));
    }

    /** Accepts both a dot and a comma as decimal separator, and spaces between digits. */
    public static OptionalDouble parse(String text) {
        if (text == null) {
            return OptionalDouble.empty();
        }
        String clean = text.replaceAll("[\\s\\u00A0\\u202F]", "").replace(',', '.');
        if (!clean.matches("[+-]?(\\d+\\.?\\d*|\\.\\d+)([eE][+-]?\\d{1,3})?")) {
            return OptionalDouble.empty();
        }
        double value = Double.parseDouble(clean);
        return Double.isFinite(value) ? OptionalDouble.of(value) : OptionalDouble.empty();
    }

    /** Rounds to eight significant digits and removes trailing zeros. */
    public static String format(double value) {
        if (value == 0) {
            return "0";
        }
        BigDecimal rounded = new BigDecimal(value)
                .round(new MathContext(8, RoundingMode.HALF_UP))
                .stripTrailingZeros();
        double size = Math.abs(value);
        return size >= 1e12 || size < 1e-6 ? rounded.toString() : rounded.toPlainString();
    }

    /** Picks a readable tick step (1, 2 or 5 times a power of ten) for a scale. */
    public static double tickStep(double range, int targetTicks) {
        double raw = Math.abs(range) / targetTicks;
        double power = Math.pow(10, Math.floor(Math.log10(raw)));
        double ratio = raw / power;
        return (ratio <= 1 ? 1 : ratio <= 2 ? 2 : ratio <= 5 ? 5 : 10) * power;
    }
}
