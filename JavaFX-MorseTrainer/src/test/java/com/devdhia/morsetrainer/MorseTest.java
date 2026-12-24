package com.devdhia.morsetrainer;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.HashSet;
import org.junit.jupiter.api.Test;

class MorseTest {

    @Test
    void encodesText() {
        assertEquals("... --- ...", Morse.encode("sos"));
        assertEquals(".... .. / - --- --", Morse.encode("  Hi   Tom "));
        assertEquals("-.-. .- ..-. .", Morse.encode("Café"));
        assertEquals("", Morse.encode("★"));
    }

    @Test
    void everyCodeIsUniqueAndReversible() {
        assertEquals(Morse.codes().size(), new HashSet<>(Morse.codes().values()).size());
        Morse.codes().forEach((letter, code) -> assertEquals(String.valueOf(letter), Morse.decode(code)));
        assertEquals("[?]", Morse.decode("........"));
    }

    @Test
    void parisLastsFiftyDots() {
        int units = Morse.signals(Morse.encode("PARIS")).stream().mapToInt(Morse.Signal::units).sum();
        assertEquals(43, units);
        // The seven-dot word gap completes the standard word of fifty dots.
        assertEquals(60_000, (units + 7) * Morse.dotMillis(20) * 20, 1e-6);
    }

    /** Keys a code with exact timing, starting at a given time. */
    private static long key(Keyer keyer, String text, long start) {
        long time = start;
        for (Morse.Signal signal : Morse.signals(Morse.encode(text))) {
            if (signal.on()) {
                keyer.press(time);
                time += signal.units() * 100L;
                keyer.release(time);
            } else {
                time += signal.units() * 100L;
            }
        }
        return time;
    }

    @Test
    void decodesHandKeying() {
        Keyer keyer = new Keyer(100);
        long end = key(keyer, "CQ DX", 1000);
        keyer.pause(end + 250);
        assertEquals("CQ DX", keyer.text());
        keyer.pause(end + 5000);
        keyer.pause(end + 9000);
        assertEquals("CQ DX", keyer.text());
        keyer.clear();
        assertEquals("", keyer.text());
    }

    @Test
    void ignoresRepeatedPressesAndReleases() {
        Keyer keyer = new Keyer(100);
        keyer.release(5);
        keyer.press(10);
        keyer.press(60);
        keyer.release(400);
        keyer.release(500);
        assertEquals("-", keyer.code());
    }

    @Test
    void rendersTheExpectedDuration() {
        byte[] sound = Sounder.render(Morse.signals("."), 100, 600);
        assertEquals(Sounder.RATE / 10 * 2, sound.length);
        assertEquals(0, sound[0]);
        boolean audible = false;
        for (int i = 1; i < sound.length; i += 2) {
            audible |= Math.abs(sound[i]) > 20;
        }
        assertTrue(audible);
        assertEquals(0, Sounder.render(java.util.List.of(), 100, 600).length);
    }
}
