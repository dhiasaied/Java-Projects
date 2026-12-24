package com.devdhia.kanbanboard;

/** Board columns, in workflow order. A limit of zero means unlimited. */
public enum Column {

    TODO("To do", 0),
    DOING("In progress", 3),
    REVIEW("Review", 0),
    DONE("Done", 0);

    private final String label;
    private final int limit;

    Column(String label, int limit) {
        this.label = label;
        this.limit = limit;
    }

    public String label() {
        return label;
    }

    public int limit() {
        return limit;
    }

    @Override
    public String toString() {
        return label;
    }
}
