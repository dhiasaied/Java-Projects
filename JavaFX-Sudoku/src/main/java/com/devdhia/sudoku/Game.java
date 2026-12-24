package com.devdhia.sudoku;

import java.util.ArrayDeque;
import java.util.Deque;

/** Player state: digits, pencil notes, undo history and conflicts. */
public class Game {

    private record Snapshot(int[] values, int[] notes) {
    }

    private final Puzzle puzzle;
    private final Deque<Snapshot> history = new ArrayDeque<>();
    private int[] values;
    private int[] notes = new int[81];
    private int hints;

    public Game(Puzzle puzzle) {
        this.puzzle = puzzle;
        this.values = puzzle.clues().clone();
    }

    public int value(int cell) {
        return values[cell];
    }

    public boolean isClue(int cell) {
        return puzzle.clues()[cell] != 0;
    }

    public boolean hasNote(int cell, int digit) {
        return (notes[cell] & 1 << digit) != 0;
    }

    public int hints() {
        return hints;
    }

    /** Writes a digit; writing the same digit again erases it. Notes of related cells are updated. */
    public void enter(int cell, int digit) {
        if (isClue(cell)) {
            return;
        }
        remember();
        values[cell] = values[cell] == digit ? 0 : digit;
        notes[cell] = 0;
        if (values[cell] != 0) {
            for (int other = 0; other < 81; other++) {
                if (related(cell, other)) {
                    notes[other] &= ~(1 << digit);
                }
            }
        }
    }

    public void toggleNote(int cell, int digit) {
        if (!isClue(cell) && values[cell] == 0) {
            remember();
            notes[cell] ^= 1 << digit;
        }
    }

    public void erase(int cell) {
        if (!isClue(cell) && (values[cell] != 0 || notes[cell] != 0)) {
            remember();
            values[cell] = 0;
            notes[cell] = 0;
        }
    }

    /** Reveals the solution of one cell. */
    public void hint(int cell) {
        int digit = puzzle.solution()[cell];
        if (!isClue(cell) && values[cell] != digit) {
            enter(cell, digit);
            hints++;
        }
    }

    public boolean undo() {
        Snapshot previous = history.pollFirst();
        if (previous == null) {
            return false;
        }
        values = previous.values();
        notes = previous.notes();
        return true;
    }

    /** True when the same digit appears twice in a row, a column or a box. */
    public boolean isConflict(int cell) {
        if (values[cell] == 0) {
            return false;
        }
        for (int other = 0; other < 81; other++) {
            if (values[other] == values[cell] && related(cell, other)) {
                return true;
            }
        }
        return false;
    }

    public int remaining(int digit) {
        int left = 9;
        for (int value : values) {
            left -= value == digit ? 1 : 0;
        }
        return Math.max(0, left);
    }

    public boolean isSolved() {
        return java.util.Arrays.equals(values, puzzle.solution());
    }

    public static boolean related(int a, int b) {
        return a != b && (a / 9 == b / 9 || a % 9 == b % 9 || Solver.box(a) == Solver.box(b));
    }

    private void remember() {
        history.push(new Snapshot(values.clone(), notes.clone()));
    }
}
