package com.devdhia.sudoku;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Random;

/** A generated grid and its only solution. */
public record Puzzle(int[] clues, int[] solution) {

    /**
     * Fills a grid at random, then removes symmetric pairs of clues for as long as the
     * solution stays unique and the target of the difficulty is not reached.
     */
    public static Puzzle generate(Difficulty difficulty, Random random) {
        int[] solution = Solver.solve(new int[81], random);
        int[] clues = solution.clone();
        List<Integer> order = new ArrayList<>();
        for (int i = 0; i <= 40; i++) {
            order.add(i);
        }
        Collections.shuffle(order, random);
        int remaining = 81;
        for (int cell : order) {
            int twin = 80 - cell;
            int removed = cell == twin ? 1 : 2;
            if (remaining - removed < difficulty.clues()) {
                continue;
            }
            clues[cell] = 0;
            clues[twin] = 0;
            if (Solver.countSolutions(clues, 2) == 1) {
                remaining -= removed;
            } else {
                clues[cell] = solution[cell];
                clues[twin] = solution[twin];
            }
        }
        return new Puzzle(clues, solution);
    }
}
