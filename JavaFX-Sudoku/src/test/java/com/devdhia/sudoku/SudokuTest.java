package com.devdhia.sudoku;

import static org.junit.jupiter.api.Assertions.assertArrayEquals;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.Arrays;
import java.util.Random;
import org.junit.jupiter.api.Test;

class SudokuTest {

    @Test
    void generatedPuzzlesHaveOneSolution() {
        for (Difficulty difficulty : Difficulty.values()) {
            for (int seed = 0; seed < 25; seed++) {
                Puzzle puzzle = Puzzle.generate(difficulty, new Random(seed));
                assertEquals(1, Solver.countSolutions(puzzle.clues(), 2));
                assertArrayEquals(puzzle.solution(), Solver.solve(puzzle.clues(), null));
                long clues = Arrays.stream(puzzle.clues()).filter(v -> v != 0).count();
                assertTrue(clues >= difficulty.clues() && clues <= difficulty.clues() + 8, difficulty + ": " + clues);
            }
        }
    }

    @Test
    void solutionsUseEachDigitOncePerUnit() {
        int[] solution = Solver.solve(new int[81], new Random(1));
        for (int a = 0; a < 81; a++) {
            for (int b = 0; b < 81; b++) {
                assertFalse(Game.related(a, b) && solution[a] == solution[b]);
            }
        }
    }

    @Test
    void contradictoryGridsHaveNoSolution() {
        int[] grid = new int[81];
        grid[0] = 5;
        grid[1] = 5;
        assertNull(Solver.solve(grid, null));
        assertEquals(2, Solver.countSolutions(new int[81], 2));
    }

    private static Game newGame() {
        return new Game(Puzzle.generate(Difficulty.EASY, new Random(4)));
    }

    private static int emptyCell(Game game, int from) {
        int cell = from;
        while (game.isClue(cell)) {
            cell++;
        }
        return cell;
    }

    @Test
    void cluesCannotBeChanged() {
        Game game = newGame();
        int clue = 0;
        while (!game.isClue(clue)) {
            clue++;
        }
        int value = game.value(clue);
        game.enter(clue, value % 9 + 1);
        game.erase(clue);
        assertEquals(value, game.value(clue));
    }

    @Test
    void undoRestoresDigitsAndNotes() {
        Game game = newGame();
        int cell = emptyCell(game, 0);
        game.toggleNote(cell, 3);
        game.enter(cell, 7);
        assertFalse(game.hasNote(cell, 3));
        assertTrue(game.undo());
        assertEquals(0, game.value(cell));
        assertTrue(game.hasNote(cell, 3));
        assertTrue(game.undo());
        assertFalse(game.undo());
    }

    @Test
    void hintsSolveThePuzzle() {
        Game game = newGame();
        for (int cell = 0; cell < 81; cell++) {
            game.hint(cell);
        }
        assertTrue(game.isSolved());
        assertEquals(0, game.remaining(1));
        assertTrue(game.hints() > 30);
    }

    @Test
    void reportsRepeatedDigits() {
        Game game = newGame();
        int cell = emptyCell(game, 0);
        int row = cell / 9;
        for (int other = row * 9; other < row * 9 + 9; other++) {
            if (game.isClue(other)) {
                game.enter(cell, game.value(other));
                assertTrue(game.isConflict(cell));
                assertTrue(game.isConflict(other));
                return;
            }
        }
    }
}
