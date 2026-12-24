package com.devdhia.habittracker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class HabitTest {

    private static final LocalDate TODAY = LocalDate.of(2026, 3, 2);

    @Test
    void currentStreakCrossesMonths() {
        Habit habit = new Habit("Read", List.of(TODAY, TODAY.minusDays(1), TODAY.minusDays(2), TODAY.minusDays(4)));
        assertEquals(3, habit.currentStreak(TODAY));
    }

    @Test
    void todayCanStillBeCompleted() {
        Habit habit = new Habit("Read", List.of(TODAY.minusDays(1), TODAY.minusDays(2)));
        assertEquals(2, habit.currentStreak(TODAY));
        assertEquals(0, habit.currentStreak(TODAY.plusDays(1)));
    }

    @Test
    void bestStreakIsKept() {
        Habit habit = new Habit("Walk", List.of(TODAY, TODAY.minusDays(10), TODAY.minusDays(11), TODAY.minusDays(12)));
        assertEquals(3, habit.bestStreak());
        assertEquals(0, new Habit("New", List.of()).bestStreak());
    }

    @Test
    void togglesAndCountsDays() {
        Habit habit = new Habit("Water", List.of());
        habit.toggle(TODAY);
        assertTrue(habit.isDone(TODAY));
        assertEquals(1, habit.countIn(YearMonth.from(TODAY)));
        assertEquals(0, habit.countIn(YearMonth.of(2026, 2)));
        habit.toggle(TODAY);
        assertFalse(habit.isDone(TODAY));
    }

    @Test
    void namesAreCleaned() {
        assertEquals("Drink water", new Habit("  Drink\t water ", List.of()).name());
        assertThrows(IllegalArgumentException.class, () -> new Habit(" ", List.of()));
    }

    @Test
    void fileRoundTrip(@TempDir Path folder) throws IOException {
        HabitFile file = new HabitFile(folder.resolve("sub/habits.tsv"));
        file.save(List.of(new Habit("Read", List.of(TODAY, TODAY.minusDays(1))), new Habit("Empty", List.of())));
        List<Habit> loaded = file.load();
        assertEquals("Read", loaded.get(0).name());
        assertEquals(2, loaded.get(0).days().size());
        assertTrue(loaded.get(1).days().isEmpty());
        Files.writeString(file.path(), "Read\tnot-a-date");
        assertThrows(IOException.class, file::load);
    }
}
