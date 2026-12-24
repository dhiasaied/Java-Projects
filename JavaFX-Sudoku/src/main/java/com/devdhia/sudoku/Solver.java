package com.devdhia.sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** Backtracking solver that always fills the cell with the fewest candidates. Zero is an empty cell. */
public final class Solver {

    private final int[] cells;
    private final int[] rows = new int[9];
    private final int[] columns = new int[9];
    private final int[] boxes = new int[9];
    private final Random random;
    private boolean valid = true;

    private Solver(int[] source, Random random) {
        this.cells = source.clone();
        this.random = random;
        for (int i = 0; i < 81; i++) {
            if (cells[i] != 0) {
                valid &= (candidates(i) & 1 << cells[i]) != 0;
                mark(i, cells[i], true);
            }
        }
    }

    /** Returns one solution, or null when the grid has none. A random source varies the result. */
    public static int[] solve(int[] grid, Random random) {
        Solver solver = new Solver(grid, random);
        return solver.valid && solver.search(1) == 1 ? solver.cells : null;
    }

    /** Counts solutions and stops as soon as {@code limit} is reached. */
    public static int countSolutions(int[] grid, int limit) {
        Solver solver = new Solver(grid, null);
        return solver.valid ? solver.search(limit) : 0;
    }

    private int search(int limit) {
        int best = -1;
        int bestCount = 10;
        for (int i = 0; i < 81 && bestCount > 1; i++) {
            if (cells[i] == 0) {
                int count = Integer.bitCount(candidates(i));
                if (count < bestCount) {
                    best = i;
                    bestCount = count;
                }
            }
        }
        if (best < 0) {
            return 1;
        }
        int found = 0;
        for (int digit : digits(candidates(best))) {
            cells[best] = digit;
            mark(best, digit, true);
            found += search(limit - found);
            if (found >= limit) {
                return found;
            }
            mark(best, digit, false);
            cells[best] = 0;
        }
        return found;
    }

    private List<Integer> digits(int mask) {
        List<Integer> digits = new ArrayList<>(9);
        for (int digit = 1; digit <= 9; digit++) {
            if ((mask & 1 << digit) != 0) {
                digits.add(digit);
            }
        }
        if (random != null) {
            Collections.shuffle(digits, random);
        }
        return digits;
    }

    private int candidates(int cell) {
        return ~(rows[cell / 9] | columns[cell % 9] | boxes[box(cell)]) & 0x3FE;
    }

    private void mark(int cell, int digit, boolean used) {
        int bit = 1 << digit;
        if (used) {
            rows[cell / 9] |= bit;
            columns[cell % 9] |= bit;
            boxes[box(cell)] |= bit;
        } else {
            rows[cell / 9] &= ~bit;
            columns[cell % 9] &= ~bit;
            boxes[box(cell)] &= ~bit;
        }
    }

    static int box(int cell) {
        return cell / 27 * 3 + cell % 9 / 3;
    }
}
