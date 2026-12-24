package com.devdhia.passwordgenerator;

/** Turns an entropy in bits into a rating and an estimated guessing time. */
public record Strength(String label, String styleClass, String guessingTime) {

    /** Assumed attack speed for the estimate: ten billion guesses per second. */
    static final double GUESSES_PER_SECOND = 1e10;

    public static Strength of(double bits) {
        String label = bits < 45 ? "Weak" : bits < 65 ? "Fair" : bits < 90 ? "Strong" : "Very strong";
        String style = bits < 45 ? "weak" : bits < 65 ? "fair" : "strong";
        // On average, half of the possibilities are tried before the right one.
        return new Strength(label, style, describe(Math.pow(2, bits - 1) / GUESSES_PER_SECOND));
    }

    static String describe(double seconds) {
        double year = 365.25 * 86_400;
        if (seconds < 1) {
            return "less than a second";
        }
        if (seconds < 60) {
            return amount(seconds, "second");
        }
        if (seconds < 3600) {
            return amount(seconds / 60, "minute");
        }
        if (seconds < 86_400) {
            return amount(seconds / 3600, "hour");
        }
        if (seconds < year) {
            return amount(seconds / 86_400, "day");
        }
        if (seconds < 1000 * year) {
            return amount(seconds / year, "year");
        }
        if (seconds < 1e6 * year) {
            return amount(seconds / year / 1000, "thousand year");
        }
        if (seconds < 1e9 * year) {
            return amount(seconds / year / 1e6, "million year");
        }
        return "over a billion years";
    }

    private static String amount(double value, String unit) {
        long rounded = Math.round(value);
        return rounded + " " + unit + (rounded == 1 && !unit.contains(" ") ? "" : "s");
    }
}
