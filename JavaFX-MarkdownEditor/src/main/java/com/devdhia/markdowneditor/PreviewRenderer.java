package com.devdhia.markdowneditor;

import java.util.List;
import java.util.function.Consumer;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;

/** Builds native JavaFX nodes from blocks. No embedded browser is involved. */
public final class PreviewRenderer {

    private final Consumer<String> onLink;

    public PreviewRenderer(Consumer<String> onLink) {
        this.onLink = onLink;
    }

    public void render(List<Block> blocks, VBox target) {
        target.getChildren().clear();
        for (Block block : blocks) {
            target.getChildren().add(node(block));
        }
    }

    private Region node(Block block) {
        if (block instanceof Block.Heading h) {
            return flow(h.spans(), "h" + h.level());
        }
        if (block instanceof Block.Paragraph p) {
            return flow(p.spans(), "paragraph");
        }
        if (block instanceof Block.Quote q) {
            VBox box = new VBox(8);
            box.getStyleClass().add("quote");
            q.blocks().forEach(inner -> box.getChildren().add(node(inner)));
            return box;
        }
        if (block instanceof Block.Code c) {
            Label code = new Label(c.text());
            code.getStyleClass().add("code-block");
            code.setMaxWidth(Double.MAX_VALUE);
            code.setWrapText(true);
            code.setMinHeight(Region.USE_PREF_SIZE);
            return code;
        }
        if (block instanceof Block.ListBlock l) {
            return list(l);
        }
        if (block instanceof Block.Table t) {
            return table(t);
        }
        Region rule = new Region();
        rule.getStyleClass().add("rule");
        return rule;
    }

    private VBox list(Block.ListBlock list) {
        VBox box = new VBox(5);
        int number = list.start();
        for (Block.Item item : list.items()) {
            Region marker;
            if (item.checked() != null) {
                CheckBox check = new CheckBox();
                check.setSelected(item.checked());
                check.setDisable(true);
                check.setOpacity(1);
                marker = check;
            } else {
                Label label = new Label(list.ordered() && item.depth() == 0 ? number++ + "." : "•");
                label.getStyleClass().add("marker");
                marker = label;
            }
            marker.setMinWidth(26);
            TextFlow flow = flow(item.spans(), "paragraph");
            HBox.setHgrow(flow, Priority.ALWAYS);
            HBox row = new HBox(marker, flow);
            row.setPadding(new javafx.geometry.Insets(0, 0, 0, item.depth() * 26));
            box.getChildren().add(row);
        }
        return box;
    }

    private GridPane table(Block.Table table) {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("table");
        for (int column = 0; column < table.header().size(); column++) {
            addCell(grid, table.header().get(column), column, 0, "table-head");
        }
        for (int row = 0; row < table.rows().size(); row++) {
            List<List<Span>> cells = table.rows().get(row);
            for (int column = 0; column < Math.min(cells.size(), table.header().size()); column++) {
                addCell(grid, cells.get(column), column, row + 1, "table-cell-text");
            }
        }
        return grid;
    }

    private void addCell(GridPane grid, List<Span> spans, int column, int row, String style) {
        TextFlow flow = flow(spans, style);
        GridPane.setHgrow(flow, Priority.ALWAYS);
        grid.add(flow, column, row);
    }

    private TextFlow flow(List<Span> spans, String style) {
        TextFlow flow = new TextFlow();
        flow.getStyleClass().add(style);
        flow.setMinWidth(0);
        for (Span span : spans) {
            Text text = new Text(span.text());
            text.getStyleClass().add("text");
            if (span.bold()) {
                text.getStyleClass().add("bold");
            }
            if (span.italic()) {
                text.getStyleClass().add("italic");
            }
            text.setStrikethrough(span.strike());
            if (span.link() != null) {
                text.getStyleClass().add("link");
                Tooltip.install(text, new Tooltip(span.link()));
                text.setOnMouseClicked(e -> onLink.accept(span.link()));
            }
            if (span.code()) {
                text.getStyleClass().add("inline-code");
            }
            flow.getChildren().add(text);
        }
        return flow;
    }
}
