package com.devdhia.typingtrainer;

/** Letter rows of the supported keyboards. */
public enum KeyboardLayout {

    QWERTY("QWERTY", "qwertyuiop", "asdfghjkl;", "zxcvbnm,./"),
    AZERTY("AZERTY", "azertyuiop", "qsdfghjklm", "wxcvbn,;:!");

    private final String label;
    private final String[] rows;

    KeyboardLayout(String label, String... rows) {
        this.label = label;
        this.rows = rows;
    }

    public String[] rows() {
        return rows.clone();
    }

    @Override
    public String toString() {
        return label;
    }
}
