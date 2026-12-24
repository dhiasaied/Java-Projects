package com.devdhia.typingtrainer;

import java.util.List;

/** Original practice texts, written for this project. */
public final class Passages {

    private Passages() {
    }

    public record Passage(String title, String text) {
        @Override
        public String toString() {
            return title;
        }
    }

    public static final List<Passage> ALL = List.of(
            new Passage("Morning market", "The market opens before sunrise. Crates of oranges line the pavement, a "
                    + "radio plays behind the counter, and the first customers argue kindly about the price of mint."),
            new Passage("Night train", "Quiet carriages roll past sleeping villages. A student reads by the window, "
                    + "a child counts the lamps, and the conductor walks slowly so that nobody wakes before the coast."),
            new Passage("Good code", "Good code explains itself. Give each function one job, choose names that a "
                    + "stranger would understand, and delete the clever trick you were so proud of last week."),
            new Passage("Salt lake", "In summer the lake turns pink and the horizon disappears. Drivers stop for a "
                    + "photo, step onto the crust of salt, and lower their voices without knowing why."),
            new Passage("Every letter", "Jovial wizards quickly mix five boxes of grape syrup, then hum while the "
                    + "old copper kettle begins to boil over a low blue flame."));
}
