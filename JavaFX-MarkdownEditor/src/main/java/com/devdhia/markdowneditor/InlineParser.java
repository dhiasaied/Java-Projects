package com.devdhia.markdowneditor;

import java.util.ArrayList;
import java.util.List;

/** Parses emphasis, code, strikethrough, links and backslash escapes inside one block. */
final class InlineParser {

    private static final String ESCAPABLE = "\\`*_{}[]()#+-.!~|>";

    private final List<Span> spans = new ArrayList<>();

    private InlineParser() {
    }

    static List<Span> parse(String text) {
        InlineParser parser = new InlineParser();
        parser.parse(text, false, false, false, null);
        return List.copyOf(parser.spans);
    }

    private void parse(String text, boolean bold, boolean italic, boolean strike, String link) {
        StringBuilder plain = new StringBuilder();
        int i = 0;
        while (i < text.length()) {
            char c = text.charAt(i);
            if (c == '\\' && i + 1 < text.length() && ESCAPABLE.indexOf(text.charAt(i + 1)) >= 0) {
                plain.append(text.charAt(i + 1));
                i += 2;
                continue;
            }
            if (c == '`') {
                int end = text.indexOf('`', i + 1);
                if (end > i + 1) {
                    flush(plain, bold, italic, strike, link);
                    spans.add(new Span(text.substring(i + 1, end), bold, italic, true, strike, link));
                    i = end + 1;
                    continue;
                }
            }
            if (c == '[' && link == null) {
                int close = text.indexOf("](", i);
                int end = close < 0 ? -1 : text.indexOf(')', close);
                if (close > i + 1 && end > close + 2) {
                    flush(plain, bold, italic, strike, null);
                    parse(text.substring(i + 1, close), bold, italic, strike, text.substring(close + 2, end).strip());
                    i = end + 1;
                    continue;
                }
            }
            String marker = markerAt(text, i);
            if (marker != null) {
                int end = closing(text, i + marker.length(), marker);
                if (end > 0) {
                    flush(plain, bold, italic, strike, link);
                    boolean strong = marker.equals("**") || marker.equals("__");
                    boolean emphasis = marker.length() == 1;
                    parse(text.substring(i + marker.length(), end), bold || strong, italic || emphasis,
                            strike || marker.equals("~~"), link);
                    i = end + marker.length();
                    continue;
                }
                plain.append(marker);
                i += marker.length();
                continue;
            }
            plain.append(c);
            i++;
        }
        flush(plain, bold, italic, strike, link);
    }

    private static String markerAt(String text, int i) {
        for (String marker : new String[]{"**", "__", "~~", "*", "_"}) {
            if (text.startsWith(marker, i)) {
                // An underscore inside a word, as in file_name, is not emphasis.
                boolean insideWord = marker.charAt(0) == '_' && i > 0 && Character.isLetterOrDigit(text.charAt(i - 1));
                return insideWord ? null : marker;
            }
        }
        return null;
    }

    private static int closing(String text, int from, String marker) {
        if (from >= text.length() || Character.isWhitespace(text.charAt(from))) {
            return -1;
        }
        int end = from;
        while ((end = text.indexOf(marker, end)) >= 0) {
            boolean partOfLonger = marker.length() == 1 && end + 1 < text.length()
                    && text.charAt(end + 1) == marker.charAt(0);
            if (partOfLonger) {
                end += 2;
                continue;
            }
            if (end > from && !Character.isWhitespace(text.charAt(end - 1))) {
                return end;
            }
            end += marker.length();
        }
        return -1;
    }

    private void flush(StringBuilder plain, boolean bold, boolean italic, boolean strike, String link) {
        if (plain.length() > 0) {
            spans.add(new Span(plain.toString(), bold, italic, false, strike, link));
            plain.setLength(0);
        }
    }
}
