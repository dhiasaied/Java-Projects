package com.devdhia.passwordgenerator;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.UncheckedIOException;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.util.List;
import java.util.Set;

/** Generates secrets with {@link SecureRandom} and measures their entropy. */
public final class PasswordGenerator {

    private final SecureRandom random = new SecureRandom();
    private final List<String> words = loadWords();

    /**
     * Draws every character uniformly from the combined alphabet, then retries until each
     * selected family is present. Retrying keeps the draw unbiased.
     */
    public String password(int length, Set<CharacterSet> sets, boolean avoidLookAlikes) {
        if (sets.isEmpty() || length < sets.size()) {
            throw new IllegalArgumentException("Select at least one family and a sufficient length");
        }
        String alphabet = alphabet(sets, avoidLookAlikes);
        while (true) {
            StringBuilder candidate = new StringBuilder(length);
            for (int i = 0; i < length; i++) {
                candidate.append(alphabet.charAt(random.nextInt(alphabet.length())));
            }
            String result = candidate.toString();
            if (sets.stream().allMatch(set -> result.chars().anyMatch(c -> CharacterSet.of((char) c) == set))) {
                return result;
            }
        }
    }

    public String passphrase(int count, String separator) {
        if (count < 1) {
            throw new IllegalArgumentException("A passphrase needs at least one word");
        }
        StringBuilder phrase = new StringBuilder();
        for (int i = 0; i < count; i++) {
            phrase.append(i == 0 ? "" : separator).append(words.get(random.nextInt(words.size())));
        }
        return phrase.toString();
    }

    public double passwordEntropy(int length, Set<CharacterSet> sets, boolean avoidLookAlikes) {
        return sets.isEmpty() ? 0 : length * log2(alphabet(sets, avoidLookAlikes).length());
    }

    public double passphraseEntropy(int count) {
        return count * log2(words.size());
    }

    List<String> words() {
        return words;
    }

    private static String alphabet(Set<CharacterSet> sets, boolean avoidLookAlikes) {
        StringBuilder alphabet = new StringBuilder();
        for (CharacterSet set : CharacterSet.values()) {
            if (sets.contains(set)) {
                alphabet.append(set.characters(avoidLookAlikes));
            }
        }
        return alphabet.toString();
    }

    private static double log2(double value) {
        return Math.log(value) / Math.log(2);
    }

    private static List<String> loadWords() {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                PasswordGenerator.class.getResourceAsStream("words.txt"), StandardCharsets.UTF_8))) {
            return reader.lines().flatMap(line -> List.of(line.trim().split("\\s+")).stream())
                    .filter(word -> !word.isEmpty()).distinct().toList();
        } catch (IOException ex) {
            throw new UncheckedIOException(ex);
        }
    }
}
