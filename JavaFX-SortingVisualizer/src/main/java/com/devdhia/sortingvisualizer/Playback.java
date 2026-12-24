package com.devdhia.sortingvisualizer;

import java.util.List;

/** Position inside a recorded run. Moving backwards undoes the operations. */
public class Playback {

    private final int[] values;
    private final List<Step> steps;
    private int position;
    private int comparisons;
    private int moves;

    public Playback(int[] source, List<Step> steps) {
        this.values = source.clone();
        this.steps = steps;
    }

    public void seek(int target) {
        int goal = Math.max(0, Math.min(steps.size(), target));
        while (position < goal) {
            Step step = steps.get(position++);
            step.apply(values);
            count(step, 1);
        }
        while (position > goal) {
            Step step = steps.get(--position);
            step.undo(values);
            count(step, -1);
        }
    }

    private void count(Step step, int amount) {
        if (step.kind() == Step.Kind.COMPARE) {
            comparisons += amount;
        } else {
            moves += amount;
        }
    }

    public int value(int index) {
        return values[index];
    }

    public int size() {
        return values.length;
    }

    public int length() {
        return steps.size();
    }

    public int comparisons() {
        return comparisons;
    }

    /** Number of swaps and writes performed so far. */
    public int moves() {
        return moves;
    }

    public boolean isFinished() {
        return position == steps.size();
    }

    /** The last operation played, or null at the beginning and at the end. */
    public Step current() {
        return position == 0 || isFinished() ? null : steps.get(position - 1);
    }
}
