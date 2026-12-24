package com.devdhia.sortingvisualizer;

import java.util.List;
import java.util.function.Consumer;

/** Sorting algorithms, each written against {@link Recorder}. */
public enum Algorithm {

    BUBBLE("Bubble sort", "O(n²)", "Swaps neighbours until no pair is out of order.", Algorithm::bubble),
    SELECTION("Selection sort", "O(n²)", "Finds the smallest remaining value and puts it in place.",
            Algorithm::selection),
    INSERTION("Insertion sort", "O(n²)", "Slides each value back into the sorted part on its left.",
            Algorithm::insertion),
    SHELL("Shell sort", "depends on gaps", "Insertion sort over shrinking distances.", Algorithm::shell),
    HEAP("Heap sort", "O(n log n)", "Builds a heap, then removes the largest value repeatedly.", Algorithm::heap),
    MERGE("Merge sort", "O(n log n)", "Sorts both halves, then merges them.", r -> merge(r, 0, r.size())),
    QUICK("Quicksort", "O(n log n)", "Splits around a middle pivot, then sorts each side.",
            r -> quick(r, 0, r.size() - 1));

    private final String label;
    private final String average;
    private final String description;
    private final Consumer<Recorder> sorter;

    Algorithm(String label, String average, String description, Consumer<Recorder> sorter) {
        this.label = label;
        this.average = average;
        this.description = description;
        this.sorter = sorter;
    }

    public String description() {
        return description;
    }

    public String average() {
        return average;
    }

    public List<Step> record(int[] values) {
        Recorder recorder = new Recorder(values);
        sorter.accept(recorder);
        return recorder.steps();
    }

    @Override
    public String toString() {
        return label;
    }

    private static void bubble(Recorder r) {
        boolean swapped = true;
        for (int end = r.size() - 1; end > 0 && swapped; end--) {
            swapped = false;
            for (int i = 0; i < end; i++) {
                if (r.less(i + 1, i)) {
                    r.swap(i, i + 1);
                    swapped = true;
                }
            }
        }
    }

    private static void selection(Recorder r) {
        for (int i = 0; i < r.size() - 1; i++) {
            int smallest = i;
            for (int j = i + 1; j < r.size(); j++) {
                if (r.less(j, smallest)) {
                    smallest = j;
                }
            }
            r.swap(i, smallest);
        }
    }

    private static void insertion(Recorder r) {
        gapInsertion(r, 1);
    }

    private static void shell(Recorder r) {
        for (int gap = r.size() / 2; gap > 0; gap /= 2) {
            gapInsertion(r, gap);
        }
    }

    private static void gapInsertion(Recorder r, int gap) {
        for (int i = gap; i < r.size(); i++) {
            for (int j = i; j >= gap && r.less(j, j - gap); j -= gap) {
                r.swap(j, j - gap);
            }
        }
    }

    private static void heap(Recorder r) {
        for (int i = r.size() / 2 - 1; i >= 0; i--) {
            sift(r, i, r.size());
        }
        for (int end = r.size() - 1; end > 0; end--) {
            r.swap(0, end);
            sift(r, 0, end);
        }
    }

    private static void sift(Recorder r, int start, int end) {
        int parent = start;
        while (2 * parent + 1 < end) {
            int child = 2 * parent + 1;
            if (child + 1 < end && r.less(child, child + 1)) {
                child++;
            }
            if (!r.less(parent, child)) {
                return;
            }
            r.swap(parent, child);
            parent = child;
        }
    }

    private static void merge(Recorder r, int from, int to) {
        if (to - from < 2) {
            return;
        }
        int middle = (from + to) / 2;
        merge(r, from, middle);
        merge(r, middle, to);
        int[] merged = new int[to - from];
        int left = from;
        int right = middle;
        for (int i = 0; i < merged.length; i++) {
            boolean takeRight = left == middle || right < to && r.less(right, left);
            merged[i] = r.get(takeRight ? right++ : left++);
        }
        for (int i = 0; i < merged.length; i++) {
            r.write(from + i, merged[i]);
        }
    }

    private static void quick(Recorder r, int low, int high) {
        if (low >= high) {
            return;
        }
        r.swap((low + high) / 2, high);
        int store = low;
        for (int i = low; i < high; i++) {
            if (r.less(i, high)) {
                r.swap(i, store++);
            }
        }
        r.swap(store, high);
        quick(r, low, store - 1);
        quick(r, store + 1, high);
    }
}
