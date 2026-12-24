package com.devdhia.booklibrary;

import java.util.List;

/** Optional starting set of classic works. Page counts are approximate and vary between editions. */
final class SampleBooks {

    private SampleBooks() {
    }

    static final List<Book> ALL = List.of(
            book("Pride and Prejudice", "Jane Austen", "Novel", 430, Status.FINISHED, 5),
            book("Great Expectations", "Charles Dickens", "Novel", 540, Status.READING, 0),
            book("Middlemarch", "George Eliot", "Novel", 880, Status.TO_READ, 0),
            book("Les Misérables", "Victor Hugo", "Novel", 1460, Status.TO_READ, 0),
            book("Dracula", "Bram Stoker", "Gothic", 420, Status.FINISHED, 4),
            book("Frankenstein", "Mary Shelley", "Gothic", 280, Status.FINISHED, 5),
            book("The Time Machine", "H. G. Wells", "Science fiction", 120, Status.FINISHED, 4),
            book("The War of the Worlds", "H. G. Wells", "Science fiction", 200, Status.TO_READ, 0),
            book("Around the World in Eighty Days", "Jules Verne", "Adventure", 250, Status.FINISHED, 4),
            book("Treasure Island", "Robert Louis Stevenson", "Adventure", 240, Status.READING, 0),
            book("The Muqaddimah", "Ibn Khaldun", "History", 460, Status.READING, 0),
            book("The Histories", "Herodotus", "History", 720, Status.TO_READ, 0),
            book("Meditations", "Marcus Aurelius", "Philosophy", 190, Status.FINISHED, 5),
            book("The Republic", "Plato", "Philosophy", 410, Status.TO_READ, 0));

    private static Book book(String title, String author, String genre, int pages, Status status, int rating) {
        return new Book(0, title, author, genre, pages, status, rating);
    }
}
