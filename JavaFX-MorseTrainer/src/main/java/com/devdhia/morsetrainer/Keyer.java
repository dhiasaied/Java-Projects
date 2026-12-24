package com.devdhia.morsetrainer;

/** Turns key presses into Morse signs by comparing their duration with the current speed. */
public class Keyer {

    private final StringBuilder code = new StringBuilder();
    private double dotMillis;
    private long pressedAt = -1;
    private long releasedAt = -1;

    public Keyer(double dotMillis) {
        this.dotMillis = dotMillis;
    }

    public void setDotMillis(double value) {
        dotMillis = value;
    }

    public void press(long now) {
        if (pressedAt >= 0) {
            return;
        }
        pause(now);
        pressedAt = now;
    }

    public void release(long now) {
        if (pressedAt < 0) {
            return;
        }
        code.append(now - pressedAt < 2 * dotMillis ? '.' : '-');
        pressedAt = -1;
        releasedAt = now;
    }

    /** Ends the current letter after two silent dots, and the word after five. */
    public void pause(long now) {
        if (releasedAt < 0 || pressedAt >= 0) {
            return;
        }
        double silence = (now - releasedAt) / dotMillis;
        char last = code.length() == 0 ? '/' : code.charAt(code.length() - 1);
        if (silence >= 2 && (last == '.' || last == '-')) {
            code.append(' ');
        }
        if (silence >= 5 && code.length() > 1 && !code.toString().endsWith("/ ")) {
            code.append("/ ");
        }
    }

    public boolean isPressed() {
        return pressedAt >= 0;
    }

    public String code() {
        return code.toString();
    }

    public String text() {
        String finished = code.toString().replaceFirst("(/ )$", "");
        return Morse.decode(finished);
    }

    public void clear() {
        code.setLength(0);
        pressedAt = -1;
        releasedAt = -1;
    }
}
