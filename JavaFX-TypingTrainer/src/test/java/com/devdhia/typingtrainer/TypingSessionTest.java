package com.devdhia.typingtrainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class TypingSessionTest {

    private static void type(TypingSession session, String text, long start, long step) {
        for (int i = 0; i < text.length(); i++) {
            session.type(text.charAt(i), start + i * step);
        }
    }

    @Test
    void measuresSpeedFromTheFirstKey() {
        TypingSession session = new TypingSession("a".repeat(61));
        type(session, "a".repeat(61), 5000, 200);
        assertTrue(session.isFinished());
        assertEquals(12_000, session.elapsedMillis(999_999));
        assertEquals(61, session.wordsPerMinute(0));
        assertEquals(100, session.accuracy());
    }

    @Test
    void correctedErrorsStillCount() {
        TypingSession session = new TypingSession("cat");
        session.type('c', 0);
        session.type('x', 10);
        assertFalse(session.isCorrect(1));
        session.backspace();
        session.type('a', 20);
        session.type('t', 30);
        assertTrue(session.isCorrect(1));
        assertEquals(75, session.accuracy());
        assertEquals(1, session.misses().get('a'));
    }

    @Test
    void nothingHappensAfterTheEnd() {
        TypingSession session = new TypingSession("a");
        session.type('a', 0);
        session.type('b', 5);
        session.backspace();
        assertEquals(1, session.position());
        assertEquals(100, session.accuracy());
    }

    @Test
    void anUntouchedSessionIsNeutral() {
        TypingSession session = new TypingSession("abc");
        session.backspace();
        assertEquals(0, session.wordsPerMinute(1000));
        assertEquals(0, session.elapsedMillis(1000));
        assertEquals(100, session.accuracy());
    }

    @Test
    void passagesCanBeTypedOnBothLayouts() {
        for (Passages.Passage passage : Passages.ALL) {
            assertTrue(passage.text().matches("[A-Za-z ,.]+"), passage.title());
            assertFalse(passage.text().contains("  "), passage.title());
        }
        String pangram = Passages.ALL.get(4).text().toLowerCase();
        for (char c = 'a'; c <= 'z'; c++) {
            assertTrue(pangram.indexOf(c) >= 0, "missing " + c);
            for (KeyboardLayout layout : KeyboardLayout.values()) {
                assertTrue(String.join("", layout.rows()).indexOf(c) >= 0, layout + " " + c);
            }
        }
    }
}
