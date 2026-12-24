package com.devdhia.sudoku;

/** Difficulty expressed as the number of clues the generator tries to keep. */
public enum Difficulty {

    EASY("Easy", 42), MEDIUM("Medium", 34), HARD("Hard", 27);

    private final String label;
    private final int clues;

    Difficulty(String label, int clues) {
        this.label = label;
        this.clues = clues;
    }

    public int clues() {
        return clues;
    }

    @Override
    public String toString() {
        return label;
    }
}
