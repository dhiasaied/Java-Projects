package com.devdhia.markdowneditor;

import java.util.List;
import java.util.Locale;

/** Writes blocks as a standalone HTML page. All text is escaped and unsafe links are dropped. */
public final class HtmlExporter {

    private HtmlExporter() {
    }

    public static String page(String title, List<Block> blocks) {
        return """
                <!DOCTYPE html>
                <html lang="en">
                <head>
                <meta charset="utf-8">
                <meta name="viewport" content="width=device-width, initial-scale=1">
                <title>%s</title>
                <style>
                body { font: 17px/1.6 "Segoe UI", system-ui, sans-serif; color: #16302d; max-width: 44rem; margin: 3rem auto; padding: 0 1.25rem; }
                h1, h2, h3 { line-height: 1.2; }
                a { color: #0b4f4a; }
                code, pre { font-family: Consolas, monospace; background: #eef3f2; }
                code { padding: .1em .3em; }
                pre { padding: 1rem; overflow-x: auto; }
                pre code { padding: 0; }
                blockquote { margin: 1.5rem 0; padding: .5rem 1.25rem; background: #fff6b3; }
                table { border-collapse: collapse; }
                th, td { text-align: left; padding: .4rem 1rem .4rem 0; border-bottom: 1px solid #c3d2cf; }
                </style>
                </head>
                <body>
                %s</body>
                </html>
                """.formatted(escape(title), body(blocks));
    }

    public static String body(List<Block> blocks) {
        StringBuilder html = new StringBuilder();
        for (Block block : blocks) {
            if (block instanceof Block.Heading h) {
                html.append("<h").append(h.level()).append('>').append(spans(h.spans())).append("</h")
                        .append(h.level()).append(">\n");
            } else if (block instanceof Block.Paragraph p) {
                html.append("<p>").append(spans(p.spans())).append("</p>\n");
            } else if (block instanceof Block.Quote q) {
                html.append("<blockquote>\n").append(body(q.blocks())).append("</blockquote>\n");
            } else if (block instanceof Block.Code c) {
                html.append("<pre><code>").append(escape(c.text())).append("</code></pre>\n");
            } else if (block instanceof Block.Rule) {
                html.append("<hr>\n");
            } else if (block instanceof Block.ListBlock l) {
                list(html, l);
            } else if (block instanceof Block.Table t) {
                html.append("<table>\n<tr>");
                t.header().forEach(cell -> html.append("<th>").append(spans(cell)).append("</th>"));
                html.append("</tr>\n");
                for (List<List<Span>> row : t.rows()) {
                    html.append("<tr>");
                    row.forEach(cell -> html.append("<td>").append(spans(cell)).append("</td>"));
                    html.append("</tr>\n");
                }
                html.append("</table>\n");
            }
        }
        return html.toString();
    }

    private static void list(StringBuilder html, Block.ListBlock list) {
        String tag = list.ordered() ? "ol" : "ul";
        html.append('<').append(tag);
        if (list.ordered() && list.start() != 1) {
            html.append(" start=\"").append(list.start()).append('"');
        }
        html.append(">\n");
        int depth = 0;
        for (int i = 0; i < list.items().size(); i++) {
            Block.Item item = list.items().get(i);
            int target = i == 0 ? 0 : Math.min(item.depth(), depth + 1);
            if (i > 0) {
                if (target > depth) {
                    html.append("\n<ul>\n");
                } else {
                    html.append("</li>\n");
                    html.append("</ul></li>\n".repeat(depth - target));
                }
            }
            depth = target;
            html.append("<li>");
            if (item.checked() != null) {
                html.append("<input type=\"checkbox\" disabled").append(item.checked() ? " checked" : "").append("> ");
            }
            html.append(spans(item.spans()));
        }
        html.append("</li>\n").append("</ul></li>\n".repeat(depth)).append("</").append(tag).append(">\n");
    }

    private static String spans(List<Span> spans) {
        StringBuilder html = new StringBuilder();
        for (Span span : spans) {
            String text = escape(span.text()).replace("\n", "<br>");
            text = span.code() ? "<code>" + text + "</code>" : text;
            text = span.strike() ? "<del>" + text + "</del>" : text;
            text = span.italic() ? "<em>" + text + "</em>" : text;
            text = span.bold() ? "<strong>" + text + "</strong>" : text;
            html.append(span.link() != null && isSafe(span.link())
                    ? "<a href=\"" + escape(span.link()) + "\">" + text + "</a>" : text);
        }
        return html.toString();
    }

    /** Accepts web and mail links, anchors and relative paths. */
    static boolean isSafe(String link) {
        String lower = link.toLowerCase(Locale.ROOT);
        return lower.startsWith("http://") || lower.startsWith("https://") || lower.startsWith("mailto:")
                || !lower.contains(":");
    }

    static String escape(String text) {
        return text.replace("&", "&amp;").replace("<", "&lt;").replace(">", "&gt;").replace("\"", "&quot;");
    }
}
