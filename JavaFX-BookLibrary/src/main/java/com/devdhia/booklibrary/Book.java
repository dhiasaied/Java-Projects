package com.devdhia.booklibrary;

/**
 * A book of the library.
 *
 * @param id     zero until the book is stored
 * @param pages  number of pages, which sets the thickness of the spine
 * @param rating from 1 to 5, or 0 when the book is not rated
 */
public record Book(long id, String title, String author, String genre, int pages, Status status, int rating) {

    public Book {
        title = title == null ? "" : title.strip();
        author = author == null ? "" : author.strip();
        genre = genre == null ? "" : genre.strip();
        if (title.isEmpty()) {
            throw new IllegalArgumentException("A book needs a title");
        }
        if (pages < 1 || pages > 10_000) {
            throw new IllegalArgumentException("The number of pages must be between 1 and 10,000");
        }
        if (rating < 0 || rating > 5) {
            throw new IllegalArgumentException("The rating must be between 0 and 5");
        }
    }

    public Book withId(long newId) {
        return new Book(newId, title, author, genre, pages, status, rating);
    }
}
