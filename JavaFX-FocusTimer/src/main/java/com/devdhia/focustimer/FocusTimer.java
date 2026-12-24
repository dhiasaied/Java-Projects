package com.devdhia.focustimer;

import java.util.EnumMap;
import java.util.Map;

/** Countdown logic. Time is supplied by the caller, so the class can be tested without waiting. */
public class FocusTimer {

    /** A long break replaces the short one after this many focus intervals. */
    public static final int SESSIONS_BEFORE_LONG_BREAK = 4;

    private final Map<Phase, Integer> minutes = new EnumMap<>(Phase.class);
    private Phase phase = Phase.FOCUS;
    private long remainingMillis;
    private boolean running;
    private int completedFocus;

    public FocusTimer() {
        for (Phase value : Phase.values()) {
            minutes.put(value, value.defaultMinutes());
        }
        reset();
    }

    public Phase phase() {
        return phase;
    }

    public boolean isRunning() {
        return running;
    }

    public int completedFocus() {
        return completedFocus;
    }

    public int minutes() {
        return minutes.get(phase);
    }

    public long remainingMillis() {
        return remainingMillis;
    }

    /** True once the current interval has been started and not finished. */
    public boolean isStarted() {
        return remainingMillis < minutes() * 60_000L;
    }

    public void select(Phase next) {
        phase = next;
        reset();
    }

    /** Sets the duration of the current phase, between 1 and 60 minutes. */
    public void setMinutes(int value) {
        minutes.put(phase, Math.max(1, Math.min(60, value)));
        reset();
    }

    public void start() {
        running = true;
    }

    public void pause() {
        running = false;
    }

    public void reset() {
        running = false;
        remainingMillis = minutes() * 60_000L;
    }

    /**
     * Advances the countdown.
     *
     * @return the phase that has just finished, or null
     */
    public Phase advance(long elapsedMillis) {
        if (!running) {
            return null;
        }
        remainingMillis = Math.max(0, remainingMillis - Math.max(0, elapsedMillis));
        if (remainingMillis > 0) {
            return null;
        }
        Phase finished = phase;
        if (finished == Phase.FOCUS) {
            completedFocus++;
        }
        select(following(finished));
        return finished;
    }

    /** Moves on without counting the current interval as completed. */
    public void skip() {
        select(phase == Phase.FOCUS ? Phase.SHORT_BREAK : Phase.FOCUS);
    }

    private Phase following(Phase finished) {
        if (finished != Phase.FOCUS) {
            return Phase.FOCUS;
        }
        return completedFocus % SESSIONS_BEFORE_LONG_BREAK == 0 ? Phase.LONG_BREAK : Phase.SHORT_BREAK;
    }

    /** Rounds up, so the display reads 25:00 at the start and 00:01 during the last second. */
    public static String clock(long millis) {
        long seconds = (millis + 999) / 1000;
        return String.format("%02d:%02d", seconds / 60, seconds % 60);
    }
}
