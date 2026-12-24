package com.devdhia.kanbanboard;

import java.time.LocalDate;
import java.util.Locale;

/** A card of the board. {@code due} may be null. */
public record Task(String id, String title, String details, String tag, Priority priority, LocalDate due,
                   Column column) {

    public Task {
        if (title == null || title.isBlank()) {
            throw new IllegalArgumentException("A task needs a title");
        }
        title = title.strip();
        details = details == null ? "" : details.strip();
        tag = tag == null ? "" : tag.strip();
    }

    public Task in(Column target) {
        return new Task(id, title, details, tag, priority, due, target);
    }

    public boolean isOverdue(LocalDate today) {
        return due != null && column != Column.DONE && due.isBefore(today);
    }

    public boolean matches(String query) {
        String needle = query.strip().toLowerCase(Locale.ROOT);
        return needle.isEmpty() || (title + "\n" + details + "\n" + tag).toLowerCase(Locale.ROOT).contains(needle);
    }
}
