package com.devdhia.sortingvisualizer;

/**
 * One elementary operation. Steps contain enough information to be played in both directions.
 * COMPARE and SWAP use two positions; WRITE replaces {@code before} by {@code after} at {@code a}.
 */
public record Step(Kind kind, int a, int b, int before, int after) {

    public enum Kind { COMPARE, SWAP, WRITE }

    public void apply(int[] values) {
        switch (kind) {
            case SWAP -> swap(values);
            case WRITE -> values[a] = after;
            default -> { }
        }
    }

    public void undo(int[] values) {
        switch (kind) {
            case SWAP -> swap(values);
            case WRITE -> values[a] = before;
            default -> { }
        }
    }

    private void swap(int[] values) {
        int kept = values[a];
        values[a] = values[b];
        values[b] = kept;
    }
}
