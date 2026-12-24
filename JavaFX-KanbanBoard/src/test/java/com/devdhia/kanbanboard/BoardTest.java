package com.devdhia.kanbanboard;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BoardTest {

    private static Task task(String id, Column column) {
        return new Task(id, "Task " + id, "", "", Priority.NORMAL, null, column);
    }

    private static List<String> ids(Board board, Column column) {
        return board.in(column).stream().map(Task::id).toList();
    }

    @Test
    void movesBeforeAnotherCard() {
        Board board = new Board(List.of(task("a", Column.TODO), task("b", Column.DOING), task("c", Column.DOING)));
        board.move("a", Column.DOING, "c");
        assertEquals(List.of("b", "a", "c"), ids(board, Column.DOING));
        board.move("b", Column.DOING, null);
        assertEquals(List.of("a", "c", "b"), ids(board, Column.DOING));
        board.move("c", Column.DOING, "c");
        assertEquals(List.of("a", "c", "b"), ids(board, Column.DOING));
    }

    @Test
    void savingAnExistingTaskKeepsItsPosition() {
        Board board = new Board(List.of(task("a", Column.TODO), task("b", Column.TODO)));
        board.save(new Task("a", "Renamed", "", "", Priority.HIGH, null, Column.TODO));
        assertEquals(List.of("a", "b"), ids(board, Column.TODO));
        assertEquals("Renamed", board.in(Column.TODO).get(0).title());
        board.remove("a");
        assertEquals(List.of("b"), ids(board, Column.TODO));
    }

    @Test
    void detectsTheWorkInProgressLimit() {
        Board board = new Board(List.of(task("1", Column.DOING), task("2", Column.DOING), task("3", Column.DOING)));
        assertFalse(board.isOverLimit(Column.DOING));
        board.save(task("4", Column.DOING));
        assertTrue(board.isOverLimit(Column.DOING));
    }

    @Test
    void knowsOverdueTasks() {
        LocalDate today = LocalDate.of(2026, 1, 10);
        Task late = new Task("x", "Late", "", "", Priority.LOW, today.minusDays(1), Column.TODO);
        assertTrue(late.isOverdue(today));
        assertFalse(late.in(Column.DONE).isOverdue(today));
    }

    @Test
    void fileRoundTripKeepsSpecialCharacters(@TempDir Path folder) throws IOException {
        BoardFile file = new BoardFile(folder.resolve("data/board.tsv"));
        List<Task> tasks = List.of(new Task("1", "Tab\there \\ é", "Line 1\nLine 2\\n", "ui", Priority.HIGH,
                LocalDate.of(2026, 2, 3), Column.REVIEW), task("2", Column.DONE));
        file.save(tasks);
        assertEquals(tasks, file.load());
    }

    @Test
    void reportsDamagedFiles(@TempDir Path folder) throws IOException {
        Path path = folder.resolve("board.tsv");
        Files.writeString(path, "nonsense");
        assertThrows(IOException.class, () -> new BoardFile(path).load());
        assertEquals(List.of(), new BoardFile(folder.resolve("missing.tsv")).load());
    }

    @Test
    void filtersWithoutCase() {
        Task task = new Task("1", "Write docs", "", "Release", Priority.LOW, null, Column.TODO);
        assertTrue(task.matches(" release "));
        assertFalse(task.matches("design"));
    }
}
