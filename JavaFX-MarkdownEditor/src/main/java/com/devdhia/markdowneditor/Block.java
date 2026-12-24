package com.devdhia.markdowneditor;

import java.util.List;

/** Block-level elements produced by {@link MarkdownParser}. */
public sealed interface Block {

    /** @param line zero-based source line, used by the outline */
    record Heading(int level, List<Span> spans, int line) implements Block {
    }

    record Paragraph(List<Span> spans) implements Block {
    }

    record Quote(List<Block> blocks) implements Block {
    }

    record Code(String language, String text) implements Block {
    }

    record ListBlock(boolean ordered, int start, List<Item> items) implements Block {
    }

    record Table(List<List<Span>> header, List<List<List<Span>>> rows) implements Block {
    }

    record Rule() implements Block {
    }

    /** @param checked null for an ordinary item, otherwise the state of a task */
    record Item(int depth, Boolean checked, List<Span> spans) {
    }
}
