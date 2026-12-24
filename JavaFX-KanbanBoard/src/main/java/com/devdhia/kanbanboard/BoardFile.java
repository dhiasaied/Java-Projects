package com.devdhia.kanbanboard;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

/** Stores the board as tab-separated UTF-8 text, one task per line. */
public class BoardFile {

    private final Path file;

    public BoardFile(Path file) {
        this.file = file;
    }

    /** Uses KANBAN_DATA_DIR when defined, otherwise a folder in the user's home directory. */
    public static BoardFile standard() {
        String custom = System.getenv("KANBAN_DATA_DIR");
        Path folder = custom == null || custom.isBlank()
                ? Path.of(System.getProperty("user.home"), ".devdhia", "kanban-board")
                : Path.of(custom);
        return new BoardFile(folder.resolve("board.tsv"));
    }

    public Path path() {
        return file;
    }

    public List<Task> load() throws IOException {
        if (Files.notExists(file)) {
            return List.of();
        }
        List<Task> tasks = new ArrayList<>();
        for (String line : Files.readAllLines(file)) {
            if (!line.isBlank()) {
                tasks.add(parse(line));
            }
        }
        return tasks;
    }

    /** Writes to a temporary file first, so an interrupted save never damages the board. */
    public void save(List<Task> tasks) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temporary, tasks.stream().map(BoardFile::format).toList());
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }

    static String format(Task t) {
        return String.join("\t", t.id(), t.column().name(), t.priority().name(),
                t.due() == null ? "" : t.due().toString(), escape(t.tag()), escape(t.title()), escape(t.details()));
    }

    static Task parse(String line) throws IOException {
        String[] f = line.split("\t", -1);
        try {
            return new Task(f[0], unescape(f[5]), unescape(f[6]), unescape(f[4]), Priority.valueOf(f[2]),
                    f[3].isEmpty() ? null : LocalDate.parse(f[3]), Column.valueOf(f[1]));
        } catch (IllegalArgumentException | DateTimeException | ArrayIndexOutOfBoundsException ex) {
            throw new IOException("Unreadable task line", ex);
        }
    }

    private static String escape(String text) {
        return text.replace("\\", "\\\\").replace("\t", "\\t").replace("\r", "").replace("\n", "\\n");
    }

    private static String unescape(String text) {
        StringBuilder out = new StringBuilder();
        for (int i = 0; i < text.length(); i++) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length()) {
                char next = text.charAt(++i);
                out.append(next == 't' ? '\t' : next == 'n' ? '\n' : next);
            } else {
                out.append(c);
            }
        }
        return out.toString();
    }
}
