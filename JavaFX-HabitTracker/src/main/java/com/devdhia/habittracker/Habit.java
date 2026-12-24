package com.devdhia.habittracker;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.Collection;
import java.util.List;
import java.util.NavigableSet;
import java.util.TreeSet;

/** A habit and the days on which it was completed. */
public class Habit {

    private String name;
    private final NavigableSet<LocalDate> days = new TreeSet<>();

    public Habit(String name, Collection<LocalDate> days) {
        rename(name);
        this.days.addAll(days);
    }

    public String name() {
        return name;
    }

    public final void rename(String newName) {
        if (newName == null || newName.isBlank()) {
            throw new IllegalArgumentException("A habit needs a name");
        }
        name = newName.strip().replaceAll("\\s+", " ");
    }

    public List<LocalDate> days() {
        return List.copyOf(days);
    }

    public boolean isDone(LocalDate day) {
        return days.contains(day);
    }

    public void toggle(LocalDate day) {
        if (!days.remove(day)) {
            days.add(day);
        }
    }

    /** Consecutive days ending today, or yesterday when today is not checked yet. */
    public int currentStreak(LocalDate today) {
        LocalDate day = isDone(today) ? today : today.minusDays(1);
        int length = 0;
        while (isDone(day)) {
            length++;
            day = day.minusDays(1);
        }
        return length;
    }

    public int bestStreak() {
        int best = 0;
        int length = 0;
        LocalDate previous = null;
        for (LocalDate day : days) {
            length = previous != null && previous.plusDays(1).equals(day) ? length + 1 : 1;
            best = Math.max(best, length);
            previous = day;
        }
        return best;
    }

    public int countIn(YearMonth month) {
        return days.subSet(month.atDay(1), true, month.atEndOfMonth(), true).size();
    }
}
