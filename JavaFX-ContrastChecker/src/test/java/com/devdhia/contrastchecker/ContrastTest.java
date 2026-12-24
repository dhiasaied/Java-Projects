package com.devdhia.contrastchecker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ContrastTest {

    private static final Rgb BLACK = new Rgb(0, 0, 0);
    private static final Rgb WHITE = new Rgb(255, 255, 255);

    @Test
    void matchesReferenceRatios() {
        assertEquals(21, Contrast.ratio(BLACK, WHITE), 1e-9);
        assertEquals(1, Contrast.ratio(WHITE, WHITE), 1e-9);
        assertEquals(4.54, Contrast.ratio(Rgb.parse("#767676").orElseThrow(), WHITE), 0.01);
    }

    @Test
    void ratioDoesNotDependOnOrder() {
        Rgb red = new Rgb(200, 30, 40);
        assertEquals(Contrast.ratio(red, WHITE), Contrast.ratio(WHITE, red), 1e-12);
    }

    @Test
    void parsesHexadecimalColours() {
        assertEquals(new Rgb(255, 170, 0), Rgb.parse("#fa0").orElseThrow());
        assertEquals(new Rgb(18, 52, 86), Rgb.parse("123456").orElseThrow());
        assertTrue(Rgb.parse("#12345").isEmpty());
        assertTrue(Rgb.parse("tomato").isEmpty());
    }

    @Test
    void hslRoundTripKeepsTheColour() {
        for (int r = 0; r < 256; r += 51) {
            for (int g = 0; g < 256; g += 51) {
                for (int b = 0; b < 256; b += 51) {
                    double[] hsl = new Rgb(r, g, b).toHsl();
                    assertEquals(new Rgb(r, g, b), Rgb.fromHsl(hsl[0], hsl[1], hsl[2]));
                }
            }
        }
    }

    @Test
    void suggestionsReachTheTarget() {
        Rgb orange = Rgb.parse("#E85D3A").orElseThrow();
        Rgb cream = Rgb.parse("#FBF3D9").orElseThrow();
        Rgb fixed = Contrast.suggest(orange, cream, 4.5).orElseThrow();
        assertTrue(Contrast.ratio(fixed, cream) >= 4.5);
        assertEquals(orange.toHsl()[0], fixed.toHsl()[0], 2);
    }

    @Test
    void reportsUnreachableTargets() {
        Rgb grey = Rgb.parse("#777777").orElseThrow();
        assertTrue(Contrast.suggest(grey, grey, 7).isEmpty());
    }

    @Test
    void visionSimulationKeepsNeutralColours() {
        for (Vision vision : Vision.values()) {
            Rgb white = vision.apply(WHITE);
            assertTrue(white.red() >= 254 && white.green() >= 254 && white.blue() >= 254, vision + " " + white);
            assertEquals(BLACK, vision.apply(BLACK));
        }
    }
}
