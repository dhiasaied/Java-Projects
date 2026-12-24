package com.devdhia.booklibrary;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.sql.Statement;
import java.util.ArrayList;
import java.util.List;

/** SQLite storage. Every query uses bound parameters. */
public class BookRepository implements AutoCloseable {

    private final Connection connection;

    public BookRepository(String jdbcUrl) throws SQLException {
        connection = DriverManager.getConnection(jdbcUrl);
        try (Statement statement = connection.createStatement()) {
            statement.executeUpdate("""
                    CREATE TABLE IF NOT EXISTS book (
                        id     INTEGER PRIMARY KEY AUTOINCREMENT,
                        title  TEXT    NOT NULL CHECK (length(title) > 0),
                        author TEXT    NOT NULL,
                        genre  TEXT    NOT NULL,
                        pages  INTEGER NOT NULL CHECK (pages > 0),
                        status TEXT    NOT NULL,
                        rating INTEGER NOT NULL CHECK (rating BETWEEN 0 AND 5)
                    )""");
        }
    }

    /** Uses LIBRARY_DATA_DIR when defined, otherwise a folder in the user's home directory. */
    public static BookRepository standard() throws SQLException, IOException {
        String custom = System.getenv("LIBRARY_DATA_DIR");
        Path folder = custom == null || custom.isBlank()
                ? Path.of(System.getProperty("user.home"), ".devdhia", "book-library")
                : Path.of(custom);
        Files.createDirectories(folder);
        return new BookRepository("jdbc:sqlite:" + folder.resolve("library.db").toAbsolutePath());
    }

    /**
     * @param query  text searched in the title, the author and the genre
     * @param status null for every status
     */
    public List<Book> find(String query, Status status) throws SQLException {
        String sql = """
                SELECT * FROM book
                WHERE (title LIKE ? ESCAPE '!' OR author LIKE ? ESCAPE '!' OR genre LIKE ? ESCAPE '!')
                  AND (? IS NULL OR status = ?)
                ORDER BY genre COLLATE NOCASE, author COLLATE NOCASE, title COLLATE NOCASE""";
        String pattern = "%" + query.strip().replace("!", "!!").replace("%", "!%").replace("_", "!_") + "%";
        try (PreparedStatement statement = connection.prepareStatement(sql)) {
            for (int i = 1; i <= 3; i++) {
                statement.setString(i, pattern);
            }
            statement.setString(4, status == null ? null : status.name());
            statement.setString(5, status == null ? null : status.name());
            List<Book> books = new ArrayList<>();
            try (ResultSet row = statement.executeQuery()) {
                while (row.next()) {
                    books.add(new Book(row.getLong("id"), row.getString("title"), row.getString("author"),
                            row.getString("genre"), row.getInt("pages"), Status.valueOf(row.getString("status")),
                            row.getInt("rating")));
                }
            }
            return books;
        }
    }

    /** Inserts a new book or updates an existing one, and returns it with its identifier. */
    public Book save(Book book) throws SQLException {
        boolean isNew = book.id() == 0;
        String sql = isNew
                ? "INSERT INTO book (title, author, genre, pages, status, rating) VALUES (?, ?, ?, ?, ?, ?)"
                : "UPDATE book SET title = ?, author = ?, genre = ?, pages = ?, status = ?, rating = ? WHERE id = ?";
        try (PreparedStatement statement = connection.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            statement.setString(1, book.title());
            statement.setString(2, book.author());
            statement.setString(3, book.genre());
            statement.setInt(4, book.pages());
            statement.setString(5, book.status().name());
            statement.setInt(6, book.rating());
            if (!isNew) {
                statement.setLong(7, book.id());
            }
            statement.executeUpdate();
            if (!isNew) {
                return book;
            }
            try (ResultSet keys = statement.getGeneratedKeys()) {
                keys.next();
                return book.withId(keys.getLong(1));
            }
        }
    }

    public void delete(long id) throws SQLException {
        try (PreparedStatement statement = connection.prepareStatement("DELETE FROM book WHERE id = ?")) {
            statement.setLong(1, id);
            statement.executeUpdate();
        }
    }

    @Override
    public void close() throws SQLException {
        connection.close();
    }
}
