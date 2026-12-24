package com.devdhia.typingtrainer;

import java.util.Map;
import java.util.TreeMap;

/** One attempt at a passage. Time is supplied by the caller. */
public class TypingSession {

    private final String text;
    private final StringBuilder typed = new StringBuilder();
    private final Map<Character, Integer> misses = new TreeMap<>();
    private long startedAt = -1;
    private long finishedAt = -1;
    private int keystrokes;
    private int errors;

    public TypingSession(String text) {
        if (text.isEmpty()) {
            throw new IllegalArgumentException("A passage cannot be empty");
        }
        this.text = text;
    }

    public void type(char c, long now) {
        if (isFinished()) {
            return;
        }
        if (startedAt < 0) {
            startedAt = now;
        }
        char expected = text.charAt(typed.length());
        typed.append(c);
        keystrokes++;
        if (c != expected) {
            errors++;
            misses.merge(Character.toLowerCase(expected), 1, Integer::sum);
        }
        if (typed.length() == text.length()) {
            finishedAt = now;
        }
    }

    /** Corrections are allowed, but the error stays in the accuracy. */
    public void backspace() {
        if (!isFinished() && typed.length() > 0) {
            typed.setLength(typed.length() - 1);
        }
    }

    public String text() {
        return text;
    }

    public int position() {
        return typed.length();
    }

    public boolean isCorrect(int index) {
        return typed.charAt(index) == text.charAt(index);
    }

    public boolean isStarted() {
        return startedAt >= 0;
    }

    public boolean isFinished() {
        return finishedAt >= 0;
    }

    public long elapsedMillis(long now) {
        return !isStarted() ? 0 : (isFinished() ? finishedAt : now) - startedAt;
    }

    /** Correct characters divided by five, per minute. */
    public int wordsPerMinute(long now) {
        long elapsed = elapsedMillis(now);
        if (elapsed < 1000) {
            return 0;
        }
        int correct = 0;
        for (int i = 0; i < typed.length(); i++) {
            correct += isCorrect(i) ? 1 : 0;
        }
        return (int) Math.round(correct / 5.0 / (elapsed / 60_000.0));
    }

    public int accuracy() {
        return keystrokes == 0 ? 100 : (int) Math.floor(100.0 * (keystrokes - errors) / keystrokes);
    }

    /** Expected characters that were missed, in lowercase, with the number of misses. */
    public Map<Character, Integer> misses() {
        return Map.copyOf(misses);
    }
}
