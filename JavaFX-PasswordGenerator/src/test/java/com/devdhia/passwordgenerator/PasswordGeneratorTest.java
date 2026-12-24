package com.devdhia.passwordgenerator;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.EnumSet;
import java.util.HashSet;
import java.util.Set;
import org.junit.jupiter.api.Test;

class PasswordGeneratorTest {

    private final PasswordGenerator generator = new PasswordGenerator();
    private final Set<CharacterSet> all = EnumSet.allOf(CharacterSet.class);

    @Test
    void containsEverySelectedFamily() {
        for (int i = 0; i < 300; i++) {
            String password = generator.password(8, all, false);
            assertEquals(8, password.length());
            for (CharacterSet set : all) {
                assertTrue(password.chars().anyMatch(c -> CharacterSet.of((char) c) == set), password);
            }
        }
    }

    @Test
    void usesOnlySelectedFamilies() {
        String password = generator.password(40, EnumSet.of(CharacterSet.DIGIT), false);
        assertTrue(password.matches("\\d{40}"));
    }

    @Test
    void avoidsLookAlikes() {
        for (int i = 0; i < 200; i++) {
            assertFalse(generator.password(40, all, true).matches(".*[Il1O0o].*"));
        }
    }

    @Test
    void doesNotRepeatItself() {
        Set<String> seen = new HashSet<>();
        for (int i = 0; i < 500; i++) {
            assertTrue(seen.add(generator.password(16, all, false)));
        }
    }

    @Test
    void buildsPassphrases() {
        assertEquals(5, generator.passphrase(5, "-").split("-").length);
        assertTrue(generator.words().size() >= 256, "word list size: " + generator.words().size());
        assertTrue(generator.words().stream().allMatch(w -> w.matches("[a-z]+")));
    }

    @Test
    void measuresEntropy() {
        assertEquals(33.219, generator.passwordEntropy(10, EnumSet.of(CharacterSet.DIGIT), false), 0.001);
        assertEquals("Weak", Strength.of(33).label());
        assertEquals("Very strong", Strength.of(110).label());
        assertEquals("less than a second", Strength.of(20).guessingTime());
    }

    @Test
    void rejectsImpossibleRequests() {
        assertThrows(IllegalArgumentException.class,
                () -> generator.password(12, EnumSet.noneOf(CharacterSet.class), false));
        assertThrows(IllegalArgumentException.class, () -> generator.password(3, all, false));
    }
}
