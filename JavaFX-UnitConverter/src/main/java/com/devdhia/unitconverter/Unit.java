package com.devdhia.unitconverter;

/**
 * A unit expressed relative to the base unit of its category:
 * {@code base = value * factor + offset}. The offset is only used by temperatures.
 */
public record Unit(String name, String symbol, double factor, double offset) {

    public Unit(String name, String symbol, double factor) {
        this(name, symbol, factor, 0);
    }

    public double toBase(double value) {
        return value * factor + offset;
    }

    public double fromBase(double base) {
        return (base - offset) / factor;
    }

    @Override
    public String toString() {
        return name + " (" + symbol + ")";
    }
}
