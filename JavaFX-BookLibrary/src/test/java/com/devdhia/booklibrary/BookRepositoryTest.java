package com.devdhia.booklibrary;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.nio.file.Path;
import java.sql.SQLException;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class BookRepositoryTest {

    private BookRepository repository;

    @BeforeEach
    void open() throws SQLException {
        repository = new BookRepository("jdbc:sqlite::memory:");
    }

    @AfterEach
    void close() throws SQLException {
        repository.close();
    }

    private static Book book(String title, Status status) {
        return new Book(0, title, "Author", "Novel", 200, status, 0);
    }

    @Test
    void insertsUpdatesAndDeletes() throws SQLException {
        Book saved = repository.save(book("Draft", Status.TO_READ));
        assertTrue(saved.id() > 0);
        repository.save(new Book(saved.id(), "Final", "A", "B", 321, Status.FINISHED, 4));
        Book loaded = repository.find("", null).get(0);
        assertEquals("Final", loaded.title());
        assertEquals(4, loaded.rating());
        repository.delete(saved.id());
        assertTrue(repository.find("", null).isEmpty());
    }

    @Test
    void searchesAndFilters() throws SQLException {
        for (Book sample : SampleBooks.ALL) {
            repository.save(sample);
        }
        assertEquals(2, repository.find("wells", null).size());
        assertEquals(1, repository.find("wells", Status.FINISHED).size());
        assertEquals(2, repository.find("gothic", null).size());
        assertEquals(14, repository.find("  ", null).size());
    }

    @Test
    void treatsSpecialCharactersAsText() throws SQLException {
        repository.save(book("100% Java", Status.TO_READ));
        repository.save(book("It's; DROP TABLE book", Status.TO_READ));
        assertEquals(1, repository.find("%", null).size());
        assertEquals(0, repository.find("_", null).size());
        assertEquals(1, repository.find("'s; DROP", null).size());
    }

    @Test
    void keepsDataBetweenSessions(@TempDir Path folder) throws SQLException {
        String url = "jdbc:sqlite:" + folder.resolve("library.db");
        try (BookRepository first = new BookRepository(url)) {
            first.save(book("Kept", Status.READING));
        }
        try (BookRepository second = new BookRepository(url)) {
            assertEquals("Kept", second.find("", Status.READING).get(0).title());
        }
    }

    @Test
    void validatesBooks() {
        assertThrows(IllegalArgumentException.class, () -> book("  ", Status.TO_READ));
        assertThrows(IllegalArgumentException.class, () -> new Book(0, "T", "", "", 0, Status.TO_READ, 0));
        assertThrows(IllegalArgumentException.class, () -> new Book(0, "T", "", "", 10, Status.TO_READ, 6));
    }

    @Test
    void spineThicknessIsLimited() {
        assertEquals(30, ShelfView.thickness(1));
        assertEquals(84, ShelfView.thickness(9000));
    }
}
