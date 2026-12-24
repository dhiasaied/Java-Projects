package com.devdhia.morsetrainer;

import java.text.Normalizer;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.stream.Collectors;

/** International Morse code: letters, digits and common punctuation. */
public final class Morse {

    private static final Map<Character, String> CODES = new LinkedHashMap<>();
    private static final Map<String, Character> LETTERS;

    static {
        String table = "A .- B -... C -.-. D -.. E . F ..-. G --. H .... I .. J .--- K -.- L .-.. M -- N -. O --- "
                + "P .--. Q --.- R .-. S ... T - U ..- V ...- W .-- X -..- Y -.-- Z --.. "
                + "0 ----- 1 .---- 2 ..--- 3 ...-- 4 ....- 5 ..... 6 -.... 7 --... 8 ---.. 9 ----. "
                + "+ .-.-. = -...- / -..-. ? ..--.. , --..-- : ---... ' .----. ( -.--. ) -.--.- @ .--.-.";
        String[] parts = table.split(" ");
        for (int i = 0; i < parts.length; i += 2) {
            CODES.put(parts[i].charAt(0), parts[i + 1]);
        }
        CODES.put('.', ".-.-.-");
        CODES.put('-', "-....-");
        LETTERS = CODES.entrySet().stream().collect(Collectors.toMap(Map.Entry::getValue, Map.Entry::getKey));
    }

    private Morse() {
    }

    /** One sound or silence. Durations are counted in dots. */
    public record Signal(boolean on, int units) {
    }

    public static Map<Character, String> codes() {
        return java.util.Collections.unmodifiableMap(CODES);
    }

    /** Letters are separated by a space and words by a slash. Unknown characters are skipped. */
    public static String encode(String text) {
        List<String> words = new ArrayList<>();
        for (String word : clean(text).split("\\s+")) {
            String code = word.chars().mapToObj(c -> CODES.get((char) c)).filter(java.util.Objects::nonNull)
                    .collect(Collectors.joining(" "));
            if (!code.isEmpty()) {
                words.add(code);
            }
        }
        return String.join(" / ", words);
    }

    /** Unknown sequences become a question mark in brackets. */
    public static String decode(String code) {
        StringBuilder text = new StringBuilder();
        for (String word : code.strip().split("\\s*/\\s*")) {
            if (text.length() > 0) {
                text.append(' ');
            }
            for (String symbol : word.strip().split("\\s+")) {
                if (!symbol.isEmpty()) {
                    Character letter = LETTERS.get(symbol);
                    text.append(letter == null ? "[?]" : letter);
                }
            }
        }
        return text.toString();
    }

    /** Standard timing: dash 3, gap 1, letter gap 3, word gap 7. */
    public static List<Signal> signals(String code) {
        List<Signal> signals = new ArrayList<>();
        String[] words = code.isBlank() ? new String[0] : code.split(" / ");
        for (int w = 0; w < words.length; w++) {
            String[] letters = words[w].split(" ");
            for (int l = 0; l < letters.length; l++) {
                for (int s = 0; s < letters[l].length(); s++) {
                    signals.add(new Signal(true, letters[l].charAt(s) == '-' ? 3 : 1));
                    boolean lastSign = s == letters[l].length() - 1;
                    boolean lastLetter = l == letters.length - 1;
                    if (!lastSign) {
                        signals.add(new Signal(false, 1));
                    } else if (!lastLetter) {
                        signals.add(new Signal(false, 3));
                    } else if (w < words.length - 1) {
                        signals.add(new Signal(false, 7));
                    }
                }
            }
        }
        return signals;
    }

    /** Length of a dot at a speed in words per minute, based on the word PARIS (50 dots). */
    public static double dotMillis(int wordsPerMinute) {
        return 1200.0 / wordsPerMinute;
    }

    private static String clean(String text) {
        return Normalizer.normalize(text, Normalizer.Form.NFD).replaceAll("\\p{M}", "").toUpperCase(Locale.ROOT)
                .strip();
    }
}
