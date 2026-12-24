package com.devdhia.booklibrary;

public enum Status {
    TO_READ("To read"), READING("Reading"), FINISHED("Finished");

    private final String label;

    Status(String label) {
        this.label = label;
    }

    @Override
    public String toString() {
        return label;
    }
}
