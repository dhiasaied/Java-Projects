package com.devdhia.kanbanboard;

import java.util.ArrayList;
import java.util.List;

/** Ordered collection of tasks. The order inside the list is the order inside each column. */
public class Board {

    private final List<Task> tasks = new ArrayList<>();

    public Board(List<Task> initial) {
        tasks.addAll(initial);
    }

    public List<Task> tasks() {
        return List.copyOf(tasks);
    }

    public List<Task> in(Column column) {
        return tasks.stream().filter(task -> task.column() == column).toList();
    }

    /** Adds a task, or replaces the one with the same id without moving it. */
    public void save(Task task) {
        int index = indexOf(task.id());
        if (index < 0) {
            tasks.add(task);
        } else {
            tasks.set(index, task);
        }
    }

    public void remove(String id) {
        tasks.removeIf(task -> task.id().equals(id));
    }

    /**
     * Moves a task before the card {@code beforeId}, or to the end of the column when
     * {@code beforeId} is null or belongs to another column.
     */
    public void move(String id, Column column, String beforeId) {
        int from = indexOf(id);
        if (from < 0 || id.equals(beforeId)) {
            return;
        }
        Task task = tasks.remove(from).in(column);
        int target = beforeId == null ? -1 : indexOf(beforeId);
        if (target >= 0 && tasks.get(target).column() == column) {
            tasks.add(target, task);
        } else {
            tasks.add(task);
        }
    }

    public boolean isOverLimit(Column column) {
        return column.limit() > 0 && in(column).size() > column.limit();
    }

    private int indexOf(String id) {
        for (int i = 0; i < tasks.size(); i++) {
            if (tasks.get(i).id().equals(id)) {
                return i;
            }
        }
        return -1;
    }
}
