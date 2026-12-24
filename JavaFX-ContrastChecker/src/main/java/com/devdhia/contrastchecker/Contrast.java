package com.devdhia.contrastchecker;

import java.util.Optional;

/** WCAG 2 relative luminance and contrast ratio. */
public final class Contrast {

    private Contrast() {
    }

    /** Success levels shown in the application. */
    public enum Level {
        AA_LARGE("AA, large text", 3.0),
        UI("AA, icons and controls", 3.0),
        AA("AA, body text", 4.5),
        AAA_LARGE("AAA, large text", 4.5),
        AAA("AAA, body text", 7.0);

        private final String label;
        private final double minimum;

        Level(String label, double minimum) {
            this.label = label;
            this.minimum = minimum;
        }

        public String label() {
            return label;
        }

        public double minimum() {
            return minimum;
        }
    }

    public static double luminance(Rgb color) {
        return 0.2126 * linear(color.red()) + 0.7152 * linear(color.green()) + 0.0722 * linear(color.blue());
    }

    public static double ratio(Rgb a, Rgb b) {
        double first = luminance(a);
        double second = luminance(b);
        return (Math.max(first, second) + 0.05) / (Math.min(first, second) + 0.05);
    }

    /**
     * Finds the text colour closest in lightness to the current one that reaches the
     * requested ratio, keeping hue and saturation.
     */
    public static Optional<Rgb> suggest(Rgb text, Rgb background, double minimum) {
        if (ratio(text, background) >= minimum) {
            return Optional.of(text);
        }
        double[] hsl = text.toHsl();
        for (int step = 1; step <= 1000; step++) {
            double distance = step / 1000.0;
            for (double lightness : new double[]{hsl[2] - distance, hsl[2] + distance}) {
                if (lightness < 0 || lightness > 1) {
                    continue;
                }
                Rgb candidate = Rgb.fromHsl(hsl[0], hsl[1], lightness);
                if (ratio(candidate, background) >= minimum) {
                    return Optional.of(candidate);
                }
            }
        }
        return Optional.empty();
    }

    static double linear(int channel) {
        double c = channel / 255.0;
        return c <= 0.04045 ? c / 12.92 : Math.pow((c + 0.055) / 1.055, 2.4);
    }
}
