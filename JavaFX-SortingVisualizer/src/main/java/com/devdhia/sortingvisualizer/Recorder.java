package com.devdhia.sortingvisualizer;

import java.util.ArrayList;
import java.util.List;

/** Array wrapper through which algorithms work, so that every operation is recorded. */
public class Recorder {

    private final int[] values;
    private final List<Step> steps = new ArrayList<>();

    public Recorder(int[] source) {
        values = source.clone();
    }

    public int size() {
        return values.length;
    }

    public int get(int index) {
        return values[index];
    }

    /** Compares two positions and records the comparison. */
    public boolean less(int a, int b) {
        steps.add(new Step(Step.Kind.COMPARE, a, b, 0, 0));
        return values[a] < values[b];
    }

    public void swap(int a, int b) {
        if (a != b) {
            add(new Step(Step.Kind.SWAP, a, b, 0, 0));
        }
    }

    public void write(int index, int value) {
        add(new Step(Step.Kind.WRITE, index, index, values[index], value));
    }

    private void add(Step step) {
        step.apply(values);
        steps.add(step);
    }

    public List<Step> steps() {
        return steps;
    }

    public int[] values() {
        return values.clone();
    }
}
