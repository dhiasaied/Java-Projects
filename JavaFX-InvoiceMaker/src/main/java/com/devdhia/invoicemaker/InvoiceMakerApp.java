package com.devdhia.invoicemaker;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.print.PageLayout;
import javafx.print.PageOrientation;
import javafx.print.Paper;
import javafx.print.Printer;
import javafx.print.PrinterJob;
import javafx.scene.Group;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Control;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputControl;
import javafx.scene.image.Image;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.transform.Scale;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/** Form on the left, live A4 page on the right. */
public class InvoiceMakerApp extends Application {

    /** Editable controls of one invoice line. */
    private record Row(HBox view, TextField description, TextField quantity, TextField price, TextField vat) {
    }

    private final TextArea seller = new TextArea();
    private final TextArea client = new TextArea();
    private final TextField number = new TextField();
    private final DatePicker date = new DatePicker();
    private final DatePicker due = new DatePicker();
    private final ComboBox<String> currency = new ComboBox<>();
    private final TextField discount = new TextField();
    private final TextField stamp = new TextField();
    private final TextArea notes = new TextArea();
    private final VBox rowBox = new VBox(6);
    private final List<Row> rows = new ArrayList<>();
    private final Button addLine = new Button("Add line");
    private final Button print = new Button("Print or save as PDF");
    private final Button save = new Button("Save");
    private final Label status = new Label();
    private final Label total = new Label();
    private final StackPane desk = new StackPane();
    private Invoice current;
    private boolean loading;
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        ScrollPane form = new ScrollPane(buildForm());
        form.getStyleClass().add("form-scroll");
        form.setFitToWidth(true);
        form.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        form.setMinWidth(540);
        form.setPrefWidth(570);
        desk.getStyleClass().add("desk");
        desk.setMinWidth(0);
        desk.setPrefWidth(620);
        HBox.setHgrow(desk, Priority.ALWAYS);
        desk.widthProperty().addListener((o, a, b) -> showPaper());
        desk.heightProperty().addListener((o, a, b) -> showPaper());

        Scene scene = new Scene(new HBox(form, desk), 1160, 780);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Invoice Maker");
        stage.setMinWidth(940);
        stage.setMinHeight(620);
        stage.setScene(scene);
        fill(example());
        stage.show();
    }

    private static Invoice example() {
        LocalDate today = LocalDate.now();
        return new Invoice("Your company\nStreet and city\nTax number", "Client name\nStreet and city",
                "INV-" + today.getYear() + "-001", today, today.plusDays(30), "TND", BigDecimal.ZERO, BigDecimal.ONE,
                "Payment by bank transfer. Thank you for your trust.", List.of(
                new Line("Interface design, 6 screens", BigDecimal.valueOf(6), new BigDecimal("180"),
                        BigDecimal.valueOf(19)),
                new Line("Desktop development, per day", BigDecimal.valueOf(8), new BigDecimal("240"),
                        BigDecimal.valueOf(19)),
                new Line("Printed user guide", BigDecimal.valueOf(3), new BigDecimal("24.500"),
                        BigDecimal.valueOf(7))));
    }

    private VBox buildForm() {
        Label title = new Label("Invoice Maker");
        title.getStyleClass().add("app-title");
        Button open = new Button("Open");
        open.setId("open");
        open.setOnAction(e -> open());
        save.setId("save");
        save.setOnAction(e -> save());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, title, spacer, open, save);
        header.setAlignment(Pos.CENTER_LEFT);

        seller.setPrefRowCount(3);
        client.setPrefRowCount(3);
        client.setId("client");
        notes.setPrefRowCount(2);
        notes.setWrapText(true);
        number.setId("number");
        discount.setId("discount");
        stamp.setId("stamp");
        currency.setId("currency");
        currency.getItems().addAll("TND", "EUR", "USD");
        date.setEditable(false);
        due.setEditable(false);
        for (TextInputControl input : new TextInputControl[]{seller, client, number, discount, stamp, notes}) {
            input.textProperty().addListener((o, a, b) -> refresh());
        }
        date.valueProperty().addListener((o, a, b) -> refresh());
        due.valueProperty().addListener((o, a, b) -> refresh());
        currency.valueProperty().addListener((o, a, b) -> refresh());

        Label linesTitle = new Label("Lines");
        linesTitle.getStyleClass().add("section");
        HBox heads = new HBox(6, head("Description", -1), head("Quantity", 62), head("Unit price", 80),
                head("VAT %", 50), head("", 66));
        addLine.setId("add-line");
        addLine.setOnAction(e -> {
            addRow(new Line("", BigDecimal.ONE, BigDecimal.ZERO, BigDecimal.valueOf(19)));
            refresh();
            rows.get(rows.size() - 1).description().requestFocus();
        });

        print.setId("print");
        print.getStyleClass().add("primary");
        print.setOnAction(e -> print());
        total.setId("total");
        total.getStyleClass().add("total");
        Region push = new Region();
        HBox.setHgrow(push, Priority.ALWAYS);
        HBox footer = new HBox(12, total, push, print);
        footer.setAlignment(Pos.CENTER_LEFT);
        status.setId("status");
        status.getStyleClass().add("status");
        status.setWrapText(true);

        VBox form = new VBox(16, header,
                new HBox(12, field("From", seller), field("Billed to", client)),
                new HBox(12, field("Invoice number", number), field("Issue date", date), field("Due date", due)),
                new VBox(6, linesTitle, heads, rowBox), addLine,
                new HBox(12, field("Currency", currency), field("Discount %", discount), field("Stamp duty", stamp)),
                field("Notes", notes), footer, status);
        form.getStyleClass().add("form");
        return form;
    }

    private static Label head(String text, double width) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        if (width < 0) {
            label.setMaxWidth(Double.MAX_VALUE);
            HBox.setHgrow(label, Priority.ALWAYS);
        } else {
            label.setMinWidth(width);
        }
        return label;
    }

    private static VBox field(String text, Control control) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        label.setLabelFor(control);
        control.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(5, label, control);
        box.setPrefWidth(150);
        box.setMinWidth(0);
        HBox.setHgrow(box, Priority.ALWAYS);
        return box;
    }

    private void addRow(Line line) {
        TextField description = new TextField(line.description());
        TextField quantity = numeric(line.quantity(), 62);
        TextField price = numeric(line.unitPrice(), 80);
        TextField vat = numeric(line.vatRate(), 50);
        description.setPromptText("Description");
        HBox.setHgrow(description, Priority.ALWAYS);
        Button remove = new Button("Remove");
        remove.setMinWidth(66);
        remove.getStyleClass().add("quiet");
        HBox view = new HBox(6, description, quantity, price, vat, remove);
        Row row = new Row(view, description, quantity, price, vat);
        int index = rows.size();
        description.setId("line-" + index + "-description");
        quantity.setId("line-" + index + "-quantity");
        price.setId("line-" + index + "-price");
        for (TextField input : new TextField[]{description, quantity, price, vat}) {
            input.textProperty().addListener((o, a, b) -> refresh());
        }
        remove.setOnAction(e -> {
            rows.remove(row);
            rowBox.getChildren().remove(view);
            refresh();
        });
        rows.add(row);
        rowBox.getChildren().add(view);
    }

    private static TextField numeric(BigDecimal value, double width) {
        TextField field = new TextField(value.toPlainString());
        field.setMinWidth(width);
        field.setMaxWidth(width);
        field.setAlignment(Pos.CENTER_RIGHT);
        return field;
    }

    private void fill(Invoice invoice) {
        loading = true;
        seller.setText(invoice.seller());
        client.setText(invoice.client());
        number.setText(invoice.number());
        date.setValue(invoice.date());
        due.setValue(invoice.due());
        currency.setValue(invoice.currency());
        discount.setText(invoice.discountPercent().toPlainString());
        stamp.setText(invoice.stampDuty().toPlainString());
        notes.setText(invoice.notes());
        rows.clear();
        rowBox.getChildren().clear();
        invoice.lines().forEach(this::addRow);
        loading = false;
        refresh();
    }

    private void refresh() {
        if (loading) {
            return;
        }
        addLine.setDisable(rows.size() >= Invoice.MAX_LINES);
        List<Line> lines = new ArrayList<>();
        boolean valid = true;
        BigDecimal percent = read(discount, BigDecimal.valueOf(100));
        BigDecimal duty = read(stamp, null);
        valid &= percent != null && duty != null;
        for (Row row : rows) {
            BigDecimal quantity = read(row.quantity(), null);
            BigDecimal price = read(row.price(), null);
            BigDecimal vat = read(row.vat(), BigDecimal.valueOf(100));
            if (quantity == null || price == null || vat == null) {
                valid = false;
            } else {
                lines.add(new Line(row.description().getText(), quantity, price, vat));
            }
        }
        print.setDisable(!valid);
        save.setDisable(!valid);
        if (!valid) {
            status.setText("Correct the highlighted numbers. The preview shows the last valid version.");
            return;
        }
        status.setText(rows.size() >= Invoice.MAX_LINES ? "The page is full: " + Invoice.MAX_LINES + " lines." : "");
        current = new Invoice(seller.getText(), client.getText(), number.getText(), date.getValue(), due.getValue(),
                currency.getValue(), percent, duty, notes.getText(), lines);
        total.setText(InvoicePaper.money(Totals.of(current).total(), Totals.decimals(current.currency())) + " "
                + current.currency());
        showPaper();
    }

    /** Reads a positive number and marks the field when it is invalid. */
    private static BigDecimal read(TextField field, BigDecimal maximum) {
        String text = field.getText().strip().replace(" ", "").replace(',', '.');
        boolean valid = text.matches("\\d{1,9}(\\.\\d{1,6})?");
        BigDecimal value = valid ? new BigDecimal(text) : null;
        if (valid && maximum != null && value.compareTo(maximum) > 0) {
            value = null;
        }
        field.getStyleClass().remove("invalid");
        if (value == null) {
            field.getStyleClass().add("invalid");
        }
        return value;
    }

    private void showPaper() {
        if (current == null || desk.getWidth() <= 0) {
            return;
        }
        InvoicePaper paper = new InvoicePaper(current);
        double factor = Math.min((desk.getWidth() - 56) / InvoicePaper.WIDTH,
                (desk.getHeight() - 56) / InvoicePaper.HEIGHT);
        paper.getTransforms().add(new Scale(factor, factor));
        desk.getChildren().setAll(new Group(paper));
    }

    private void print() {
        PrinterJob job = PrinterJob.createPrinterJob();
        if (job == null) {
            status.setText("No printer is installed on this computer.");
            return;
        }
        if (!job.showPrintDialog(stage)) {
            return;
        }
        PageLayout layout = job.getPrinter().createPageLayout(Paper.A4, PageOrientation.PORTRAIT,
                Printer.MarginType.HARDWARE_MINIMUM);
        InvoicePaper paper = new InvoicePaper(current);
        // The scene gives the page its style sheets and its layout before printing.
        new Scene(new Group(paper));
        paper.applyCss();
        paper.layout();
        double factor = Math.min(layout.getPrintableWidth() / InvoicePaper.WIDTH,
                layout.getPrintableHeight() / InvoicePaper.HEIGHT);
        paper.getTransforms().add(new Scale(factor, factor));
        boolean printed = job.printPage(layout, paper) && job.endJob();
        status.setText(printed ? "Invoice sent to " + job.getPrinter().getName() + "."
                : "Printing failed. Check the printer and try again.");
    }

    private void save() {
        FileChooser chooser = chooser();
        chooser.setInitialFileName(current.number().replaceAll("[^\\w.-]", "_") + ".invoice");
        File file = chooser.showSaveDialog(stage);
        if (file != null) {
            try {
                InvoiceFile.save(current, file.toPath());
                status.setText("Saved " + file.getName() + ".");
            } catch (IOException ex) {
                status.setText("The invoice could not be saved. Choose another folder and try again.");
            }
        }
    }

    private void open() {
        File file = chooser().showOpenDialog(stage);
        if (file != null) {
            try {
                fill(InvoiceFile.open(file.toPath()));
                status.setText("Opened " + file.getName() + ".");
            } catch (IOException ex) {
                status.setText("This file is not a valid invoice.");
            }
        }
    }

    private static FileChooser chooser() {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Invoice", "*.invoice"));
        return chooser;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
