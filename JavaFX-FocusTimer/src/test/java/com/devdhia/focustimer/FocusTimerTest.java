package com.devdhia.focustimer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class FocusTimerTest {

    private static void complete(FocusTimer timer) {
        timer.start();
        timer.advance(timer.remainingMillis());
    }

    @Test
    void onlyCountsDownWhileRunning() {
        FocusTimer timer = new FocusTimer();
        assertNull(timer.advance(5000));
        assertEquals(25 * 60_000, timer.remainingMillis());
        timer.start();
        timer.advance(5000);
        timer.pause();
        timer.advance(5000);
        assertEquals(25 * 60_000 - 5000, timer.remainingMillis());
        assertTrue(timer.isStarted());
    }

    @Test
    void finishingFocusLeadsToABreak() {
        FocusTimer timer = new FocusTimer();
        timer.start();
        assertEquals(Phase.FOCUS, timer.advance(25 * 60_000));
        assertEquals(Phase.SHORT_BREAK, timer.phase());
        assertEquals(1, timer.completedFocus());
        assertFalse(timer.isRunning());
    }

    @Test
    void fourthBreakIsLong() {
        FocusTimer timer = new FocusTimer();
        for (int i = 0; i < 3; i++) {
            complete(timer);
            assertEquals(Phase.SHORT_BREAK, timer.phase());
            complete(timer);
        }
        complete(timer);
        assertEquals(Phase.LONG_BREAK, timer.phase());
    }

    @Test
    void skippingDoesNotCount() {
        FocusTimer timer = new FocusTimer();
        timer.skip();
        assertEquals(Phase.SHORT_BREAK, timer.phase());
        assertEquals(0, timer.completedFocus());
    }

    @Test
    void durationsAreLimitedAndRememberedPerPhase() {
        FocusTimer timer = new FocusTimer();
        timer.setMinutes(90);
        assertEquals(60, timer.minutes());
        timer.setMinutes(0);
        assertEquals(1, timer.minutes());
        timer.select(Phase.SHORT_BREAK);
        assertEquals(5, timer.minutes());
        timer.select(Phase.FOCUS);
        assertEquals(1, timer.minutes());
    }

    @Test
    void clockRoundsUp() {
        assertEquals("25:00", FocusTimer.clock(25 * 60_000));
        assertEquals("00:01", FocusTimer.clock(1));
        assertEquals("00:00", FocusTimer.clock(0));
    }

    @Test
    void chimeIsNotSilentAndDoesNotStartWithAClick() {
        byte[] sound = Chime.render();
        assertEquals(0, sound[0]);
        boolean audible = false;
        for (byte b : sound) {
            audible |= Math.abs(b) > 20;
        }
        assertTrue(audible);
    }
}
