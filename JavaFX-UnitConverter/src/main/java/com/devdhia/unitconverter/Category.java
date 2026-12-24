package com.devdhia.unitconverter;

import java.util.List;

/** Unit families. The first unit pair of each list is the default selection. */
public enum Category {

    LENGTH("Length", 0, 6, List.of(
            new Unit("Metre", "m", 1),
            new Unit("Kilometre", "km", 1000),
            new Unit("Centimetre", "cm", 0.01),
            new Unit("Millimetre", "mm", 0.001),
            new Unit("Mile", "mi", 1609.344),
            new Unit("Yard", "yd", 0.9144),
            new Unit("Foot", "ft", 0.3048),
            new Unit("Inch", "in", 0.0254))),

    MASS("Mass", 0, 3, List.of(
            new Unit("Kilogram", "kg", 1),
            new Unit("Gram", "g", 0.001),
            new Unit("Tonne", "t", 1000),
            new Unit("Pound", "lb", 0.45359237),
            new Unit("Ounce", "oz", 0.028349523125))),

    TEMPERATURE("Temperature", 0, 1, List.of(
            new Unit("Celsius", "°C", 1, 273.15),
            new Unit("Fahrenheit", "°F", 5.0 / 9.0, 459.67 * 5.0 / 9.0),
            new Unit("Kelvin", "K", 1))),

    VOLUME("Volume", 0, 3, List.of(
            new Unit("Litre", "L", 1),
            new Unit("Millilitre", "mL", 0.001),
            new Unit("Cubic metre", "m³", 1000),
            new Unit("US gallon", "gal", 3.785411784),
            new Unit("US cup", "cup", 0.2365882365),
            new Unit("US fluid ounce", "fl oz", 0.0295735295625))),

    AREA("Area", 0, 3, List.of(
            new Unit("Square metre", "m²", 1),
            new Unit("Hectare", "ha", 10_000),
            new Unit("Square kilometre", "km²", 1_000_000),
            new Unit("Square foot", "ft²", 0.09290304),
            new Unit("Acre", "ac", 4046.8564224))),

    SPEED("Speed", 0, 1, List.of(
            new Unit("Kilometre per hour", "km/h", 1 / 3.6),
            new Unit("Mile per hour", "mph", 0.44704),
            new Unit("Metre per second", "m/s", 1),
            new Unit("Knot", "kn", 1852.0 / 3600.0))),

    DATA("Data", 2, 6, List.of(
            new Unit("Byte", "B", 1),
            new Unit("Kilobyte", "kB", 1e3),
            new Unit("Megabyte", "MB", 1e6),
            new Unit("Gigabyte", "GB", 1e9),
            new Unit("Terabyte", "TB", 1e12),
            new Unit("Kibibyte", "KiB", 1024),
            new Unit("Mebibyte", "MiB", 1024.0 * 1024),
            new Unit("Gibibyte", "GiB", 1024.0 * 1024 * 1024)));

    private final String label;
    private final int defaultFrom;
    private final int defaultTo;
    private final List<Unit> units;

    Category(String label, int defaultFrom, int defaultTo, List<Unit> units) {
        this.label = label;
        this.defaultFrom = defaultFrom;
        this.defaultTo = defaultTo;
        this.units = units;
    }

    public String label() {
        return label;
    }

    public List<Unit> units() {
        return units;
    }

    public Unit defaultFrom() {
        return units.get(defaultFrom);
    }

    public Unit defaultTo() {
        return units.get(defaultTo);
    }
}
