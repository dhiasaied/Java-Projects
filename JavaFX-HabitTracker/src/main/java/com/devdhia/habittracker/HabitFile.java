package com.devdhia.habittracker;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

/** Stores one habit per line: its name, a tab, then the completed dates separated by commas. */
public class HabitFile {

    private final Path file;

    public HabitFile(Path file) {
        this.file = file;
    }

    /** Uses HABIT_DATA_DIR when defined, otherwise a folder in the user's home directory. */
    public static HabitFile standard() {
        String custom = System.getenv("HABIT_DATA_DIR");
        Path folder = custom == null || custom.isBlank()
                ? Path.of(System.getProperty("user.home"), ".devdhia", "habit-tracker")
                : Path.of(custom);
        return new HabitFile(folder.resolve("habits.tsv"));
    }

    public Path path() {
        return file;
    }

    public List<Habit> load() throws IOException {
        List<Habit> habits = new ArrayList<>();
        if (Files.notExists(file)) {
            return habits;
        }
        try {
            for (String line : Files.readAllLines(file)) {
                if (line.isBlank()) {
                    continue;
                }
                String[] parts = line.split("\t", 2);
                List<LocalDate> days = parts.length < 2 || parts[1].isBlank() ? List.of()
                        : Arrays.stream(parts[1].split(",")).map(LocalDate::parse).toList();
                habits.add(new Habit(parts[0], days));
            }
        } catch (DateTimeException | IllegalArgumentException ex) {
            throw new IOException("Unreadable habit file", ex);
        }
        return habits;
    }

    /** Writes to a temporary file first, so an interrupted save never damages the history. */
    public void save(List<Habit> habits) throws IOException {
        Files.createDirectories(file.toAbsolutePath().getParent());
        Path temporary = file.resolveSibling(file.getFileName() + ".tmp");
        Files.write(temporary, habits.stream()
                .map(h -> h.name() + "\t" + String.join(",", h.days().stream().map(LocalDate::toString).toList()))
                .toList());
        Files.move(temporary, file, StandardCopyOption.REPLACE_EXISTING);
    }
}
