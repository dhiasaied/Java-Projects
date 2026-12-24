package com.devdhia.focustimer;

/** The three kinds of interval and their default duration in minutes. */
public enum Phase {

    FOCUS("Focus", 25),
    SHORT_BREAK("Short break", 5),
    LONG_BREAK("Long break", 15);

    private final String label;
    private final int defaultMinutes;

    Phase(String label, int defaultMinutes) {
        this.label = label;
        this.defaultMinutes = defaultMinutes;
    }

    public String label() {
        return label;
    }

    public int defaultMinutes() {
        return defaultMinutes;
    }
}
