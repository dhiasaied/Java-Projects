package com.devdhia.contrastchecker;

import java.util.Optional;

/** An opaque sRGB colour with channels from 0 to 255. */
public record Rgb(int red, int green, int blue) {

    /** Accepts #RGB and #RRGGBB, with or without the leading hash. */
    public static Optional<Rgb> parse(String text) {
        String hex = text == null ? "" : text.trim().replaceFirst("^#", "");
        if (hex.matches("[0-9a-fA-F]{3}")) {
            hex = hex.replaceAll("(.)", "$1$1");
        }
        if (!hex.matches("[0-9a-fA-F]{6}")) {
            return Optional.empty();
        }
        int value = Integer.parseInt(hex, 16);
        return Optional.of(new Rgb(value >> 16, value >> 8 & 0xFF, value & 0xFF));
    }

    public String hex() {
        return String.format("#%02X%02X%02X", red, green, blue);
    }

    /** Hue in degrees, saturation and lightness between 0 and 1. */
    public double[] toHsl() {
        double r = red / 255.0;
        double g = green / 255.0;
        double b = blue / 255.0;
        double max = Math.max(r, Math.max(g, b));
        double min = Math.min(r, Math.min(g, b));
        double lightness = (max + min) / 2;
        double delta = max - min;
        if (delta == 0) {
            return new double[]{0, 0, lightness};
        }
        double saturation = delta / (1 - Math.abs(2 * lightness - 1));
        double hue = max == r ? ((g - b) / delta + 6) % 6 : max == g ? (b - r) / delta + 2 : (r - g) / delta + 4;
        return new double[]{hue * 60, Math.min(1, saturation), lightness};
    }

    public static Rgb fromHsl(double hue, double saturation, double lightness) {
        return new Rgb(channel(0, hue, saturation, lightness), channel(8, hue, saturation, lightness),
                channel(4, hue, saturation, lightness));
    }

    private static int channel(int n, double hue, double saturation, double lightness) {
        double k = (n + hue / 30) % 12;
        double a = saturation * Math.min(lightness, 1 - lightness);
        double value = lightness - a * Math.max(-1, Math.min(Math.min(k - 3, 9 - k), 1));
        return (int) Math.round(Math.max(0, Math.min(1, value)) * 255);
    }
}
