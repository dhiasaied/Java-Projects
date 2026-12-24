package com.devdhia.invoicemaker;

import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.time.format.DateTimeFormatter;
import java.util.Locale;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** The A4 page (595 by 842 points) used for both the preview and printing. */
public class InvoicePaper extends VBox {

    public static final double WIDTH = 595;
    public static final double HEIGHT = 842;
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    public InvoicePaper(Invoice invoice) {
        getStyleClass().add("paper");
        getStylesheets().add(getClass().getResource("paper.css").toExternalForm());
        setMinSize(WIDTH, HEIGHT);
        setPrefSize(WIDTH, HEIGHT);
        setMaxSize(WIDTH, HEIGHT);
        int decimals = Totals.decimals(invoice.currency());
        Totals totals = Totals.of(invoice);

        Label title = label("Invoice", "paper-title");
        Label number = label(invoice.number(), "paper-number");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        VBox dates = new VBox(2, label("Issued " + DAY.format(invoice.date()), "paper-text"),
                label("Due " + DAY.format(invoice.due()), "paper-text"));
        dates.setAlignment(Pos.TOP_RIGHT);
        HBox head = new HBox(new VBox(-2, title, number), spacer, dates);

        HBox parties = new HBox(30, party("From", invoice.seller()), party("Billed to", invoice.client()));

        GridPane items = new GridPane();
        items.getStyleClass().add("paper-items");
        double[] widths = {214, 66, 92, 48, 95};
        for (int i = 0; i < widths.length; i++) {
            ColumnConstraints column = new ColumnConstraints(widths[i]);
            column.setHalignment(i == 0 ? HPos.LEFT : HPos.RIGHT);
            items.getColumnConstraints().add(column);
        }
        String[] heads = {"Description", "Quantity", "Unit price", "VAT", "Amount"};
        for (int i = 0; i < heads.length; i++) {
            items.add(cell(heads[i], i == 0, "paper-head"), i, 0);
        }
        int row = 1;
        for (Line line : invoice.lines()) {
            items.add(cell(line.description(), true, "paper-cell"), 0, row);
            items.add(cell(plain(line.quantity()), false, "paper-cell"), 1, row);
            items.add(cell(money(line.unitPrice(), decimals), false, "paper-cell"), 2, row);
            items.add(cell(plain(line.vatRate()) + "%", false, "paper-cell"), 3, row);
            items.add(cell(money(Totals.amount(line, decimals), decimals), false, "paper-cell"), 4, row);
            row++;
        }

        GridPane sums = new GridPane();
        sums.setHgap(26);
        sums.setVgap(4);
        sums.setAlignment(Pos.TOP_RIGHT);
        addSum(sums, "Subtotal", totals.subtotal(), decimals, "paper-text");
        if (totals.discount().signum() > 0) {
            addSum(sums, "Discount " + plain(invoice.discountPercent()) + "%", totals.discount().negate(), decimals,
                    "paper-text");
        }
        totals.vat().forEach((rate, tax) -> addSum(sums, "VAT " + plain(rate) + "%", tax, decimals, "paper-text"));
        if (totals.stampDuty().signum() > 0) {
            addSum(sums, "Stamp duty", totals.stampDuty(), decimals, "paper-text");
        }
        addSum(sums, "Total " + invoice.currency(), totals.total(), decimals, "paper-total");

        Region bottom = new Region();
        VBox.setVgrow(bottom, Priority.ALWAYS);
        Label notes = label(invoice.notes(), "paper-text");
        notes.setWrapText(true);
        notes.setMaxHeight(70);
        setSpacing(24);
        getChildren().addAll(head, parties, items, sums, bottom, notes);
    }

    private static VBox party(String title, String text) {
        Label content = label(text.isBlank() ? "Not filled in" : text, "paper-text");
        content.setWrapText(true);
        content.setMaxHeight(92);
        VBox box = new VBox(3, label(title, "paper-label"), content);
        box.setPrefWidth(243);
        return box;
    }

    private static Label cell(String text, boolean first, String style) {
        Label label = label(text, style);
        label.setMaxWidth(Double.MAX_VALUE);
        label.setAlignment(first ? Pos.CENTER_LEFT : Pos.CENTER_RIGHT);
        return label;
    }

    private static void addSum(GridPane grid, String name, BigDecimal value, int decimals, String style) {
        Label amount = label(money(value, decimals), style);
        GridPane.setHalignment(amount, HPos.RIGHT);
        grid.addRow(grid.getRowCount(), label(name, style), amount);
    }

    private static Label label(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().add(style);
        return label;
    }

    static String money(BigDecimal value, int decimals) {
        String pattern = "#,##0" + (decimals > 0 ? "." + "0".repeat(decimals) : "");
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ENGLISH)).format(value);
    }

    private static String plain(BigDecimal value) {
        return value.signum() == 0 ? "0" : value.stripTrailingZeros().toPlainString();
    }
}
