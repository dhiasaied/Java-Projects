package com.devdhia.markdowneditor;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/** Parses a practical subset of Markdown into {@link Block} objects. */
public final class MarkdownParser {

    private static final Pattern HEADING = Pattern.compile("(#{1,6})\\s+(.+?)\\s*#*\\s*");
    private static final Pattern ITEM = Pattern.compile("(\\s*)([-*+]|\\d{1,9}[.)])\\s+(.*)");
    private static final Pattern TASK = Pattern.compile("\\[([ xX])]\\s+(.*)");
    private static final Pattern RULE = Pattern.compile("\\s*([-*_])(\\s*\\1){2,}\\s*");
    private static final Pattern DIVIDER = Pattern.compile("\\s*\\|?\\s*:?-+:?\\s*(\\|\\s*:?-+:?\\s*)*\\|?\\s*");

    private MarkdownParser() {
    }

    public static List<Block> parse(String source) {
        return parse(source.replace("\r\n", "\n").replace("\t", "    ").split("\n", -1));
    }

    private static List<Block> parse(String[] lines) {
        List<Block> blocks = new ArrayList<>();
        int i = 0;
        while (i < lines.length) {
            String line = lines[i];
            if (line.isBlank()) {
                i++;
                continue;
            }
            if (line.startsWith("```")) {
                StringBuilder code = new StringBuilder();
                int j = i + 1;
                while (j < lines.length && !lines[j].startsWith("```")) {
                    code.append(code.length() == 0 && j == i + 1 ? "" : "\n").append(lines[j++]);
                }
                blocks.add(new Block.Code(line.substring(3).strip(), code.toString()));
                i = j + 1;
                continue;
            }
            Matcher heading = HEADING.matcher(line);
            if (heading.matches()) {
                blocks.add(new Block.Heading(heading.group(1).length(), InlineParser.parse(heading.group(2)), i));
                i++;
                continue;
            }
            if (RULE.matcher(line).matches()) {
                blocks.add(new Block.Rule());
                i++;
                continue;
            }
            if (line.startsWith(">")) {
                List<String> inner = new ArrayList<>();
                while (i < lines.length && lines[i].startsWith(">")) {
                    inner.add(lines[i++].replaceFirst("^> ?", ""));
                }
                blocks.add(new Block.Quote(parse(inner.toArray(String[]::new))));
                continue;
            }
            if (ITEM.matcher(line).matches()) {
                i = readList(lines, i, blocks);
                continue;
            }
            if (isTable(lines, i)) {
                List<List<Span>> header = cells(line);
                List<List<List<Span>>> rows = new ArrayList<>();
                i += 2;
                while (i < lines.length && lines[i].contains("|")) {
                    rows.add(cells(lines[i++]));
                }
                blocks.add(new Block.Table(header, rows));
                continue;
            }
            StringBuilder paragraph = new StringBuilder();
            while (i < lines.length && !lines[i].isBlank() && (paragraph.length() == 0 || !startsBlock(lines, i))) {
                if (paragraph.length() > 0) {
                    paragraph.append(' ');
                }
                boolean hardBreak = lines[i].endsWith("  ");
                paragraph.append(lines[i++].strip()).append(hardBreak ? "\n" : "");
            }
            blocks.add(new Block.Paragraph(InlineParser.parse(paragraph.toString().replace("\n ", "\n").strip())));
        }
        return blocks;
    }

    private static int readList(String[] lines, int from, List<Block> blocks) {
        int i = from;
        List<Block.Item> items = new ArrayList<>();
        String firstMarker = null;
        while (i < lines.length) {
            Matcher matcher = ITEM.matcher(lines[i]);
            if (!matcher.matches() || RULE.matcher(lines[i]).matches()) {
                break;
            }
            int depth = Math.min(4, matcher.group(1).length() / 2);
            boolean ordered = Character.isDigit(matcher.group(2).charAt(0));
            if (firstMarker == null) {
                firstMarker = matcher.group(2);
            } else if (depth == 0 && ordered != Character.isDigit(firstMarker.charAt(0))) {
                break;
            }
            Matcher task = TASK.matcher(matcher.group(3));
            boolean isTask = task.matches();
            items.add(new Block.Item(depth, isTask ? !task.group(1).isBlank() : null,
                    InlineParser.parse(isTask ? task.group(2) : matcher.group(3))));
            i++;
        }
        boolean ordered = Character.isDigit(firstMarker.charAt(0));
        int start = ordered ? Integer.parseInt(firstMarker.substring(0, firstMarker.length() - 1)) : 1;
        blocks.add(new Block.ListBlock(ordered, start, items));
        return i;
    }

    private static boolean startsBlock(String[] lines, int i) {
        String line = lines[i];
        return line.startsWith("```") || line.startsWith(">") || HEADING.matcher(line).matches()
                || RULE.matcher(line).matches() || ITEM.matcher(line).matches() || isTable(lines, i);
    }

    private static boolean isTable(String[] lines, int i) {
        return lines[i].contains("|") && i + 1 < lines.length && lines[i + 1].contains("-")
                && lines[i + 1].contains("|") && DIVIDER.matcher(lines[i + 1]).matches();
    }

    private static List<List<Span>> cells(String line) {
        String content = line.strip().replaceFirst("^\\|", "").replaceFirst("(?<!\\\\)\\|$", "");
        List<List<Span>> cells = new ArrayList<>();
        for (String cell : content.split("(?<!\\\\)\\|", -1)) {
            cells.add(InlineParser.parse(cell.strip()));
        }
        return cells;
    }
}
