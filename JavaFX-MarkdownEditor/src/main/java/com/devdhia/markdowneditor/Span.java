package com.devdhia.markdowneditor;

/** A run of text with uniform formatting. {@code link} is null for ordinary text. */
public record Span(String text, boolean bold, boolean italic, boolean code, boolean strike, String link) {
}
