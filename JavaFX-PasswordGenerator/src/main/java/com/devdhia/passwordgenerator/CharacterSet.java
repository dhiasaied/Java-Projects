package com.devdhia.passwordgenerator;

/** Character families a password can be built from. */
public enum CharacterSet {

    LOWER("Lowercase letters", "abcdefghijklmnopqrstuvwxyz"),
    UPPER("Uppercase letters", "ABCDEFGHIJKLMNOPQRSTUVWXYZ"),
    DIGIT("Digits", "0123456789"),
    SYMBOL("Symbols", "!@#$%^&*()-_=+[]{};:,.?/");

    private static final String LOOK_ALIKES = "Il1O0o";

    private final String label;
    private final String characters;

    CharacterSet(String label, String characters) {
        this.label = label;
        this.characters = characters;
    }

    public String label() {
        return label;
    }

    public String characters(boolean avoidLookAlikes) {
        if (!avoidLookAlikes) {
            return characters;
        }
        StringBuilder kept = new StringBuilder();
        for (char c : characters.toCharArray()) {
            if (LOOK_ALIKES.indexOf(c) < 0) {
                kept.append(c);
            }
        }
        return kept.toString();
    }

    /** Finds the family of a character, used to colour the result. */
    public static CharacterSet of(char c) {
        for (CharacterSet set : values()) {
            if (set.characters.indexOf(c) >= 0) {
                return set;
            }
        }
        return SYMBOL;
    }
}
