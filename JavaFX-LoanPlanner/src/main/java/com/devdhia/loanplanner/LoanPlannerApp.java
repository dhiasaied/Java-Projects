package com.devdhia.loanplanner;

import java.io.File;
import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Currency;
import java.util.Locale;
import java.util.function.DoubleFunction;
import java.util.function.Function;
import javafx.application.Application;
import javafx.beans.property.ReadOnlyObjectWrapper;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;

/** Builds the interface and recalculates the schedule whenever a setting changes. */
public class LoanPlannerApp extends Application {

    private final ComboBox<String> currency = new ComboBox<>();
    private final Label headline = new Label();
    private final Label summary = new Label();
    private final Label saving = new Label();
    private final Label status = new Label();
    private final YearChart chart = new YearChart();
    private final TableView<Payment> table = new TableView<>();
    private final ToggleButton yearly = new ToggleButton("By year");
    private final ToggleButton monthly = new ToggleButton("By month");
    private Slider amount;
    private Slider rate;
    private Slider years;
    private Slider extra;
    private Schedule schedule;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app");
        ScrollPane controls = new ScrollPane(buildControls(stage));
        controls.getStyleClass().add("controls-scroll");
        controls.setFitToWidth(true);
        controls.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        root.setLeft(controls);
        root.setCenter(buildResults());

        Scene scene = new Scene(root, 1080, 740);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Loan Planner");
        stage.setMinWidth(860);
        stage.setMinHeight(620);
        stage.setScene(scene);
        recalculate();
        stage.show();
    }

    private VBox buildControls(Stage stage) {
        Label title = new Label("Loan Planner");
        title.getStyleClass().add("app-title");
        currency.getItems().addAll("TND", "EUR", "USD");
        currency.setValue("TND");
        currency.setId("currency");
        currency.setMaxWidth(Double.MAX_VALUE);
        currency.valueProperty().addListener((o, a, b) -> recalculate());

        VBox box = new VBox(20, title, new VBox(6, fieldLabel("Currency"), currency));
        box.getStyleClass().add("controls");
        amount = addSlider(box, "amount", "Amount borrowed", 1000, 500_000, 80_000, 1000, v -> plain(v, 0));
        rate = addSlider(box, "rate", "Yearly rate (%)", 0, 20, 8.5, 0.05, v -> plain(v, 2));
        years = addSlider(box, "years", "Duration (years)", 1, 30, 15, 1, v -> plain(v, 0));
        extra = addSlider(box, "extra", "Extra payment each month", 0, 2000, 0, 10, v -> plain(v, 0));

        Button export = new Button("Export schedule as CSV");
        export.setId("export");
        export.setMaxWidth(Double.MAX_VALUE);
        export.setOnAction(e -> export(stage));
        status.getStyleClass().add("status");
        status.setWrapText(true);
        box.getChildren().addAll(export, status);
        return box;
    }

    private static Label fieldLabel(String text) {
        Label label = new Label(text);
        label.getStyleClass().add("field-label");
        return label;
    }

    /** Pairs a slider with a text field, so values can be dragged or typed. */
    private Slider addSlider(VBox parent, String id, String text, double min, double max, double initial,
                             double step, DoubleFunction<String> format) {
        Slider slider = new Slider(min, max, initial);
        slider.setId(id);
        slider.setBlockIncrement(step);
        TextField field = new TextField(format.apply(initial));
        field.setId(id + "-field");
        slider.valueProperty().addListener((o, a, b) -> {
            double snapped = Math.min(max, Math.round(b.doubleValue() / step) * step);
            if (Math.abs(snapped - b.doubleValue()) > 1e-9) {
                slider.setValue(snapped);
                return;
            }
            if (!field.isFocused()) {
                field.setText(format.apply(snapped));
            }
            recalculate();
        });
        Runnable commit = () -> {
            try {
                double typed = Double.parseDouble(field.getText().replaceAll("[\\s,]", ""));
                slider.setValue(Math.max(min, Math.min(max, typed)));
            } catch (NumberFormatException ex) {
                // The previous valid value is restored below.
            }
            field.setText(format.apply(slider.getValue()));
        };
        field.setOnAction(e -> commit.run());
        field.focusedProperty().addListener((o, a, focused) -> {
            if (!focused) {
                commit.run();
            }
        });
        Label label = fieldLabel(text);
        label.setLabelFor(field);
        parent.getChildren().add(new VBox(6, label, field, slider));
        return slider;
    }

    private VBox buildResults() {
        headline.setId("headline");
        headline.getStyleClass().add("headline");
        headline.setMinHeight(Region.USE_PREF_SIZE);
        summary.getStyleClass().add("summary");
        summary.setWrapText(true);
        saving.setId("saving");
        saving.getStyleClass().add("saving");
        saving.setWrapText(true);
        saving.setMinHeight(Region.USE_PREF_SIZE);
        saving.managedProperty().bind(saving.visibleProperty());

        ToggleGroup group = new ToggleGroup();
        for (ToggleButton button : new ToggleButton[]{yearly, monthly}) {
            button.setToggleGroup(group);
            button.setOnAction(e -> {
                button.setSelected(true);
                fillTable();
            });
        }
        yearly.setSelected(true);
        monthly.setId("monthly");
        Label tableTitle = new Label("Repayment schedule");
        tableTitle.getStyleClass().add("section-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox tableBar = new HBox(6, tableTitle, spacer, yearly, monthly);

        table.setId("table");
        table.getColumns().add(column("Period", p -> String.valueOf(p.period())));
        table.getColumns().add(column("Paid", p -> amountOnly(p.paid())));
        table.getColumns().add(column("Interest", p -> amountOnly(p.interest())));
        table.getColumns().add(column("Capital", p -> amountOnly(p.capital())));
        table.getColumns().add(column("Balance", p -> amountOnly(p.balance())));
        table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_LAST_COLUMN);
        VBox.setVgrow(table, Priority.ALWAYS);
        table.setMinHeight(120);

        VBox box = new VBox(14, new VBox(2, headline, summary), saving, chart, tableBar, table);
        box.getStyleClass().add("results");
        return box;
    }

    private TableColumn<Payment, String> column(String title, Function<Payment, String> text) {
        TableColumn<Payment, String> column = new TableColumn<>(title);
        column.setCellValueFactory(row -> new ReadOnlyObjectWrapper<>(text.apply(row.getValue())));
        column.setSortable(false);
        column.setReorderable(false);
        return column;
    }

    private void recalculate() {
        if (extra == null) {
            return;
        }
        int decimals = Currency.getInstance(currency.getValue()).getDefaultFractionDigits();
        BigDecimal principal = BigDecimal.valueOf(Math.round(amount.getValue()));
        int months = (int) Math.round(years.getValue()) * 12;
        BigDecimal added = BigDecimal.valueOf(Math.round(extra.getValue()));
        double percent = Math.round(rate.getValue() * 100) / 100.0;
        schedule = Schedule.of(new Loan(principal, percent, months, added, decimals));

        headline.setText(money(schedule.instalment()) + " per month");
        summary.setText("You repay " + money(schedule.totalPaid()) + " in total, including "
                + money(schedule.totalInterest()) + " of interest.");
        saving.setVisible(added.signum() > 0);
        if (added.signum() > 0) {
            Schedule reference = Schedule.of(new Loan(principal, percent, months, BigDecimal.ZERO, decimals));
            int earlier = reference.months().size() - schedule.months().size();
            saving.setText("Adding " + money(added) + " each month ends the loan " + duration(earlier)
                    + " earlier and saves "
                    + money(reference.totalInterest().subtract(schedule.totalInterest())) + " of interest.");
        }
        chart.show(schedule.years(), this::money);
        fillTable();
    }

    private static String duration(int months) {
        int y = months / 12;
        int m = months % 12;
        String yearText = y == 0 ? "" : y + (y == 1 ? " year" : " years");
        String monthText = m == 0 && y > 0 ? "" : m + (m == 1 ? " month" : " months");
        return (yearText + " " + monthText).trim();
    }

    private void fillTable() {
        table.getItems().setAll(yearly.isSelected() ? schedule.years() : schedule.months());
        table.scrollTo(0);
    }

    private void export(Stage stage) {
        FileChooser chooser = new FileChooser();
        chooser.setInitialFileName("loan-schedule.csv");
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("CSV file", "*.csv"));
        File file = chooser.showSaveDialog(stage);
        if (file == null) {
            return;
        }
        try {
            Files.writeString(file.toPath(), schedule.toCsv());
            status.setText("Saved " + file.getName() + ".");
        } catch (IOException ex) {
            status.setText("The file could not be saved. Choose another folder and try again.");
        }
    }

    private String money(BigDecimal value) {
        int decimals = Currency.getInstance(currency.getValue()).getDefaultFractionDigits();
        return plain(value.doubleValue(), decimals) + " " + currency.getValue();
    }

    /** Table cells omit the currency, which is already shown in the headline. */
    private String amountOnly(BigDecimal value) {
        return plain(value.doubleValue(), Currency.getInstance(currency.getValue()).getDefaultFractionDigits());
    }

    private static String plain(double value, int decimals) {
        String pattern = "#,##0" + (decimals > 0 ? "." + "0".repeat(decimals) : "");
        return new DecimalFormat(pattern, DecimalFormatSymbols.getInstance(Locale.ENGLISH)).format(value);
    }

    public static void main(String[] args) {
        launch(args);
    }
}
