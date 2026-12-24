package com.devdhia.sortingvisualizer;

import java.util.Random;

/** Starting orders. Every dataset contains the values 1 to n, except the one with few values. */
public enum Dataset {

    SHUFFLED("Shuffled"), NEARLY_SORTED("Nearly sorted"), REVERSED("Reversed"), FEW_VALUES("Few values");

    private final String label;

    Dataset(String label) {
        this.label = label;
    }

    public int[] create(int size, Random random) {
        int[] values = new int[size];
        for (int i = 0; i < size; i++) {
            values[i] = this == REVERSED ? size - i : i + 1;
        }
        if (this == FEW_VALUES) {
            for (int i = 0; i < size; i++) {
                values[i] = Math.max(1, (random.nextInt(5) + 1) * size / 5);
            }
        } else if (this == SHUFFLED) {
            for (int i = size - 1; i > 0; i--) {
                swap(values, i, random.nextInt(i + 1));
            }
        } else if (this == NEARLY_SORTED) {
            for (int i = 0; i < Math.max(1, size / 10); i++) {
                int from = random.nextInt(size);
                swap(values, from, Math.min(size - 1, from + 1 + random.nextInt(4)));
            }
        }
        return values;
    }

    private static void swap(int[] values, int a, int b) {
        int kept = values[a];
        values[a] = values[b];
        values[b] = kept;
    }

    @Override
    public String toString() {
        return label;
    }
}
