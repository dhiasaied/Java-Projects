package com.devdhia.unitconverter;

import java.util.OptionalDouble;
import javafx.animation.TranslateTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Builds the interface and connects it to {@link Converter}. */
public class UnitConverterApp extends Application {

    private final TextField input = new TextField("10");
    private final Label output = new Label();
    private final Label message = new Label();
    private final ComboBox<Unit> fromBox = new ComboBox<>();
    private final ComboBox<Unit> toBox = new ComboBox<>();
    private final GridPane table = new GridPane();
    private final RulerView ruler = new RulerView(this::setValueFromRuler);
    private Category category = Category.LENGTH;
    private boolean updating;
    private boolean dragging;

    @Override
    public void start(Stage stage) {
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app");
        root.setLeft(buildCategories());
        root.setCenter(buildWorkspace());

        Scene scene = new Scene(root, 980, 660);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Unit Converter");
        stage.setMinWidth(760);
        stage.setMinHeight(600);
        stage.setScene(scene);
        selectCategory(Category.LENGTH);
        stage.show();
        input.requestFocus();
        input.selectAll();
    }

    private VBox buildCategories() {
        Label title = new Label("Unit\nConverter");
        title.getStyleClass().add("app-title");
        VBox box = new VBox(4, title);
        box.getStyleClass().add("sidebar");
        ToggleGroup group = new ToggleGroup();
        for (Category item : Category.values()) {
            ToggleButton button = new ToggleButton(item.label());
            button.setId("category-" + item.name().toLowerCase());
            button.getStyleClass().add("category");
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
            button.setToggleGroup(group);
            button.setSelected(item == category);
            button.setOnAction(e -> {
                button.setSelected(true);
                selectCategory(item);
            });
            box.getChildren().add(button);
        }
        return box;
    }

    private ScrollPane buildWorkspace() {
        input.setId("input");
        input.getStyleClass().add("value-input");
        input.textProperty().addListener((o, a, b) -> refresh());
        input.setOnAction(e -> copyResult());
        output.setId("output");
        output.getStyleClass().add("value-output");
        output.setMinWidth(0);
        message.getStyleClass().add("message");
        fromBox.setId("from");
        toBox.setId("to");
        fromBox.setMaxWidth(Double.MAX_VALUE);
        toBox.setMaxWidth(Double.MAX_VALUE);
        fromBox.valueProperty().addListener((o, a, b) -> refresh());
        toBox.valueProperty().addListener((o, a, b) -> refresh());

        Button swap = new Button("Swap");
        swap.setId("swap");
        swap.setMinWidth(Region.USE_PREF_SIZE);
        swap.setOnAction(e -> swapUnits());
        Button copy = new Button("Copy result");
        copy.setId("copy");
        copy.setMinWidth(Region.USE_PREF_SIZE);
        copy.getStyleClass().add("primary");
        copy.setOnAction(e -> copyResult());

        VBox left = new VBox(8, fromBox, input);
        VBox right = new VBox(8, toBox, output);
        for (VBox side : new VBox[]{left, right}) {
            HBox.setHgrow(side, Priority.ALWAYS);
            side.setPrefWidth(280);
            side.setMinWidth(0);
        }
        HBox converter = new HBox(20, left, swap, right);
        converter.setAlignment(Pos.TOP_CENTER);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(12, message, spacer, copy);
        actions.setAlignment(Pos.CENTER_LEFT);

        Label tableTitle = new Label("Same value in every unit");
        tableTitle.getStyleClass().add("section-title");
        table.setHgap(28);
        table.setVgap(8);

        VBox lower = new VBox(14, actions, tableTitle, table);
        lower.getStyleClass().add("padded");
        VBox upper = new VBox(converter);
        upper.getStyleClass().add("padded");
        VBox content = new VBox(18, upper, ruler, lower);
        content.getStyleClass().add("workspace");
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        return scroll;
    }

    private void selectCategory(Category next) {
        updating = true;
        category = next;
        fromBox.getItems().setAll(next.units());
        toBox.getItems().setAll(next.units());
        fromBox.setValue(next.defaultFrom());
        toBox.setValue(next.defaultTo());
        updating = false;
        refresh();
    }

    private void swapUnits() {
        OptionalDouble value = Converter.parse(input.getText());
        Unit from = fromBox.getValue();
        Unit to = toBox.getValue();
        updating = true;
        fromBox.setValue(to);
        toBox.setValue(from);
        value.ifPresent(v -> input.setText(Converter.format(Converter.convert(v, from, to))));
        updating = false;
        refresh();
    }

    private void setValueFromRuler(double value) {
        dragging = true;
        input.setText(Converter.format(value));
        dragging = false;
    }

    private void refresh() {
        Unit from = fromBox.getValue();
        Unit to = toBox.getValue();
        if (updating || from == null || to == null) {
            return;
        }
        input.getStyleClass().remove("invalid");
        OptionalDouble parsed = Converter.parse(input.getText());
        table.getChildren().clear();
        if (parsed.isEmpty()) {
            output.setText("…");
            message.setText("Type a number such as 12.5 or 12,5.");
            if (!input.getText().isBlank()) {
                input.getStyleClass().add("invalid");
            }
            return;
        }
        double value = parsed.getAsDouble();
        output.setText(Converter.format(Converter.convert(value, from, to)));
        message.setText(isBelowAbsoluteZero(value, from)
                ? "This temperature is below absolute zero."
                : "Drag the ruler to change the value.");
        ruler.show(value, from, to, !dragging);

        int index = 0;
        for (Unit unit : category.units()) {
            Label amount = new Label(Converter.format(Converter.convert(value, from, unit)));
            amount.getStyleClass().add("table-value");
            Label name = new Label(unit.toString());
            name.getStyleClass().add("table-unit");
            int column = index % 2 * 2;
            table.add(name, column, index / 2);
            table.add(amount, column + 1, index / 2);
            index++;
        }
    }

    private boolean isBelowAbsoluteZero(double value, Unit unit) {
        return category == Category.TEMPERATURE && unit.toBase(value) < -1e-9;
    }

    private void copyResult() {
        if (Converter.parse(input.getText()).isEmpty()) {
            shakeInput();
            return;
        }
        ClipboardContent content = new ClipboardContent();
        content.putString(output.getText());
        Clipboard.getSystemClipboard().setContent(content);
        message.setText("Copied " + output.getText() + " " + toBox.getValue().symbol() + ".");
    }

    private void shakeInput() {
        TranslateTransition shake = new TranslateTransition(Duration.millis(55), input);
        shake.setFromX(-6);
        shake.setToX(6);
        shake.setCycleCount(4);
        shake.setAutoReverse(true);
        shake.setOnFinished(e -> input.setTranslateX(0));
        shake.play();
    }

    public static void main(String[] args) {
        launch(args);
    }
}
