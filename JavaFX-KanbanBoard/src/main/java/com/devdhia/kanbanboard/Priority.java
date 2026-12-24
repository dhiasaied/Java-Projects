package com.devdhia.kanbanboard;

public enum Priority {
    LOW("Low"), NORMAL("Normal"), HIGH("High");

    private final String label;

    Priority(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
