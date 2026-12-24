package com.devdhia.markdowneditor;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertInstanceOf;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.util.List;
import org.junit.jupiter.api.Test;

class MarkdownTest {

    private static String html(String markdown) {
        return HtmlExporter.body(MarkdownParser.parse(markdown)).strip();
    }

    @Test
    void parsesInlineFormatting() {
        assertEquals("<p><strong>a</strong> <em>b</em> <code>c*d*</code> <del>e</del></p>", html("**a** *b* `c*d*` ~~e~~"));
        assertEquals("<p><strong>x </strong><strong><em>y</em></strong><strong> z</strong></p>", html("**x *y* z**"));
    }

    @Test
    void leavesOrdinaryCharactersAlone() {
        assertEquals("<p>snake_case_name and 2 * 3 * 4</p>", html("snake_case_name and 2 * 3 * 4"));
        assertEquals("<p>*not italic*</p>", html("\\*not italic\\*"));
        assertEquals("<p>**open</p>", html("**open"));
    }

    @Test
    void parsesBlocks() {
        List<Block> blocks = MarkdownParser.parse("# T\n\ntext\nmore\n\n---\n> quote\n\n```java\na\n\nb\n```");
        assertInstanceOf(Block.Heading.class, blocks.get(0));
        assertEquals("text more", ((Block.Paragraph) blocks.get(1)).spans().get(0).text());
        assertInstanceOf(Block.Rule.class, blocks.get(2));
        assertInstanceOf(Block.Quote.class, blocks.get(3));
        assertEquals("a\n\nb", ((Block.Code) blocks.get(4)).text());
    }

    @Test
    void parsesListsAndTasks() {
        Block.ListBlock list = (Block.ListBlock) MarkdownParser.parse("3. a\n  - [x] b\n4. c").get(0);
        assertTrue(list.ordered());
        assertEquals(3, list.start());
        assertEquals(1, list.items().get(1).depth());
        assertTrue(list.items().get(1).checked());
        assertEquals("<ul>\n<li>a\n<ul>\n<li>b</li>\n</ul></li>\n<li>c</li>\n</ul>", html("- a\n  - b\n- c"));
    }

    @Test
    void parsesTables() {
        Block.Table table = (Block.Table) MarkdownParser.parse("| A | B |\n|---|:-:|\n| 1 | 2 |\n| 3 | 4 |").get(0);
        assertEquals(2, table.header().size());
        assertEquals("4", table.rows().get(1).get(1).get(0).text());
    }

    @Test
    void exportEscapesHtmlAndRejectsScripts() {
        assertEquals("<p>&lt;script&gt;alert(1)&lt;/script&gt;</p>", html("<script>alert(1)</script>"));
        assertFalse(html("[x](javascript:alert)").contains("href"));
        assertTrue(html("[x](https://openjfx.io)").contains("<a href=\"https://openjfx.io\">x</a>"));
    }

    @Test
    void acceptsUnfinishedDocuments() {
        for (String text : new String[]{"", "```", "[a](", "|", "**", "- ", "> ", "#", "* * *", "| a |\n|--|"}) {
            MarkdownParser.parse(text);
        }
    }

    @Test
    void headingsRememberTheirLine() {
        assertEquals(2, ((Block.Heading) MarkdownParser.parse("a\n\n## B").get(1)).line());
    }
}
