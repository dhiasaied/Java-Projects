package com.devdhia.unitconverter;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

import org.junit.jupiter.api.Test;

class ConverterTest {

    private static Unit unit(Category category, String symbol) {
        return category.units().stream().filter(u -> u.symbol().equals(symbol)).findFirst().orElseThrow();
    }

    private static double convert(Category category, double value, String from, String to) {
        return Converter.convert(value, unit(category, from), unit(category, to));
    }

    @Test
    void convertsKnownValues() {
        assertEquals(1.609344, convert(Category.LENGTH, 1, "mi", "km"), 1e-12);
        assertEquals(12, convert(Category.LENGTH, 1, "ft", "in"), 1e-9);
        assertEquals(16, convert(Category.MASS, 1, "lb", "oz"), 1e-9);
        assertEquals(36, convert(Category.SPEED, 10, "m/s", "km/h"), 1e-9);
        assertEquals(1024, convert(Category.DATA, 1, "GiB", "MiB"), 1e-9);
    }

    @Test
    void convertsTemperaturesWithOffset() {
        assertEquals(212, convert(Category.TEMPERATURE, 100, "°C", "°F"), 1e-9);
        assertEquals(-40, convert(Category.TEMPERATURE, -40, "°F", "°C"), 1e-9);
        assertEquals(273.15, convert(Category.TEMPERATURE, 0, "°C", "K"), 1e-9);
    }

    @Test
    void everyPairSurvivesARoundTrip() {
        for (Category category : Category.values()) {
            for (Unit a : category.units()) {
                for (Unit b : category.units()) {
                    double back = Converter.convert(Converter.convert(37.5, a, b), b, a);
                    assertEquals(37.5, back, 1e-7, a + " -> " + b);
                }
            }
        }
    }

    @Test
    void parsesCommonNumberStyles() {
        assertEquals(1234.5, Converter.parse("1 234,5").orElseThrow());
        assertEquals(-0.5, Converter.parse("-.5").orElseThrow());
        assertTrue(Converter.parse("12abc").isEmpty());
        assertTrue(Converter.parse("").isEmpty());
        assertTrue(Converter.parse("1e999").isEmpty());
    }

    @Test
    void formatsWithoutNoise() {
        assertEquals("0.3", Converter.format(0.1 + 0.2));
        assertEquals("1000000", Converter.format(1_000_000));
        assertEquals("0", Converter.format(0));
    }

    @Test
    void tickStepsAreReadable() {
        assertEquals(2, Converter.tickStep(20, 10), 1e-12);
        assertEquals(5, Converter.tickStep(33, 9), 1e-12);
    }
}
