package com.devdhia.contrastchecker;

import java.util.EnumMap;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.image.Image;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.shape.SVGPath;
import javafx.stage.Stage;

/** Half of the window is a live specimen painted in the tested pair, the other half holds the tools. */
public class ContrastCheckerApp extends Application {

    private final VBox specimen = new VBox(18);
    private final Label ratioLabel = new Label();
    private final Label verdict = new Label();
    private final Label heading = new Label("Reading should be effortless");
    private final Label body = new Label("Body text is judged at its real size. If you lean towards the screen to read "
            + "this paragraph, some of your visitors will not read it at all.");
    private final Label small = new Label("Captions and form hints need the same ratio as body text.");
    private final Label sampleButton = new Label("Sample button");
    private final SVGPath icon = new SVGPath();
    private final Map<Contrast.Level, Label> results = new EnumMap<>(Contrast.Level.class);
    private final ComboBox<Vision> vision = new ComboBox<>();
    private final Button fixAa = new Button();
    private final Button fixAaa = new Button();
    private final Label status = new Label();
    private ColorEditor text;
    private ColorEditor background;

    @Override
    public void start(Stage stage) {
        text = new ColorEditor("Text", "text-hex", new Rgb(0xE8, 0x5D, 0x3A), this::refresh);
        background = new ColorEditor("Background", "background-hex", new Rgb(0xFB, 0xF3, 0xD9), this::refresh);

        ScrollPane tools = new ScrollPane(buildTools());
        tools.setFitToWidth(true);
        tools.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        tools.getStyleClass().add("tools-scroll");
        buildSpecimen();
        HBox root = new HBox(specimen, tools);
        HBox.setHgrow(specimen, Priority.ALWAYS);

        Scene scene = new Scene(root, 1060, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Contrast Checker");
        stage.setMinWidth(820);
        stage.setMinHeight(620);
        stage.setScene(scene);
        refresh();
        stage.show();
    }

    private void buildSpecimen() {
        specimen.setId("specimen");
        specimen.getStyleClass().add("specimen");
        specimen.setMinWidth(0);
        ratioLabel.setId("ratio");
        ratioLabel.getStyleClass().add("ratio");
        ratioLabel.setMinHeight(Region.USE_PREF_SIZE);
        verdict.setId("verdict");
        verdict.getStyleClass().add("verdict");
        heading.getStyleClass().add("specimen-heading");
        body.getStyleClass().add("specimen-body");
        small.getStyleClass().add("specimen-small");
        for (Label label : new Label[]{verdict, heading, body, small}) {
            label.setWrapText(true);
            label.setMinHeight(Region.USE_PREF_SIZE);
        }
        icon.setContent("M12 2 A10 10 0 1 0 12 22 A10 10 0 1 0 12 2 Z M10.6 16.6 L6 12 L7.5 10.5 L10.6 13.6 L16.7 7.5 L18.2 9 Z");
        icon.setFillRule(javafx.scene.shape.FillRule.EVEN_ODD);
        icon.setScaleX(1.3);
        icon.setScaleY(1.3);
        sampleButton.getStyleClass().add("sample-button");
        HBox controls = new HBox(20, sampleButton, icon);
        controls.setAlignment(Pos.CENTER_LEFT);
        Region spacer = new Region();
        VBox.setVgrow(spacer, Priority.ALWAYS);
        specimen.getChildren().addAll(new VBox(-6, ratioLabel, verdict), spacer, heading, body, small, controls);
    }

    private VBox buildTools() {
        Label title = new Label("Contrast Checker");
        title.getStyleClass().add("app-title");

        Button swap = new Button("Swap colours");
        swap.setId("swap");
        swap.setOnAction(e -> {
            Rgb previous = text.get();
            text.set(background.get());
            background.set(previous);
        });
        Button copy = new Button("Copy CSS");
        copy.setId("copy");
        copy.setOnAction(e -> copyCss());
        HBox actions = new HBox(10, swap, copy);

        GridPane grid = new GridPane();
        grid.setHgap(14);
        grid.setVgap(7);
        int row = 0;
        for (Contrast.Level level : Contrast.Level.values()) {
            Label result = new Label();
            result.setId("level-" + level.name().toLowerCase());
            result.setMinWidth(54);
            results.put(level, result);
            Label minimum = new Label(String.format(Locale.ENGLISH, "%.1f : 1", level.minimum()));
            minimum.getStyleClass().add("muted");
            Label name = new Label(level.label());
            GridPane.setHgrow(name, Priority.ALWAYS);
            name.setMaxWidth(Double.MAX_VALUE);
            grid.addRow(row++, result, name, minimum);
        }

        fixAa.setId("fix-aa");
        fixAaa.setId("fix-aaa");
        for (Button button : new Button[]{fixAa, fixAaa}) {
            button.setMaxWidth(Double.MAX_VALUE);
            button.setAlignment(Pos.CENTER_LEFT);
        }

        vision.setId("vision");
        vision.getItems().addAll(Vision.values());
        vision.setValue(Vision.TYPICAL);
        vision.setMaxWidth(Double.MAX_VALUE);
        vision.valueProperty().addListener((o, a, b) -> refresh());
        status.getStyleClass().add("muted");

        VBox box = new VBox(20, title, text, background, actions,
                section("WCAG 2 results", grid),
                section("Closest passing text colour", new VBox(8, fixAa, fixAaa)),
                section("Preview as seen with", vision), status);
        box.getStyleClass().add("tools");
        return box;
    }

    private static VBox section(String title, Region content) {
        Label label = new Label(title);
        label.getStyleClass().add("section-title");
        return new VBox(10, label, content);
    }

    private void refresh() {
        if (text == null || background == null || results.isEmpty()) {
            return;
        }
        double ratio = Contrast.ratio(text.get(), background.get());
        // Rounded down so that a failing 4.499 is never displayed as 4.50.
        ratioLabel.setText(String.format(Locale.ENGLISH, "%.2f", Math.floor(ratio * 100) / 100));
        verdict.setText(ratio >= 7 ? "Excellent for every text size"
                : ratio >= 4.5 ? "Good for body text"
                : ratio >= 3 ? "Large text, icons and controls only"
                : "Too low for text or controls");
        results.forEach((level, label) -> {
            boolean pass = ratio >= level.minimum();
            label.setText(pass ? "Pass" : "Fail");
            label.getStyleClass().setAll("label", "result", pass ? "pass" : "fail");
        });
        offer(fixAa, "AA", 4.5);
        offer(fixAaa, "AAA", 7);
        paintSpecimen();
    }

    private void offer(Button button, String name, double minimum) {
        Optional<Rgb> suggestion = Contrast.suggest(text.get(), background.get(), minimum);
        boolean alreadyPasses = suggestion.isPresent() && suggestion.get().equals(text.get());
        button.setDisable(suggestion.isEmpty() || alreadyPasses);
        button.setText(suggestion.isEmpty() ? name + ": not reachable on this background"
                : alreadyPasses ? name + ": already reached"
                : name + ": use " + suggestion.get().hex());
        suggestion.ifPresent(color -> button.setOnAction(e -> text.set(color)));
    }

    private void paintSpecimen() {
        String fg = vision.getValue().apply(text.get()).hex();
        String bg = vision.getValue().apply(background.get()).hex();
        specimen.setStyle("-fx-background-color: " + bg + ";");
        for (Label label : new Label[]{ratioLabel, verdict, heading, body, small}) {
            label.setStyle("-fx-text-fill: " + fg + ";");
        }
        sampleButton.setStyle("-fx-text-fill: " + bg + "; -fx-background-color: " + fg + ";");
        icon.setStyle("-fx-fill: " + fg + ";");
    }

    private void copyCss() {
        ClipboardContent content = new ClipboardContent();
        content.putString("color: " + text.get().hex() + ";\nbackground-color: " + background.get().hex() + ";");
        Clipboard.getSystemClipboard().setContent(content);
        status.setText("CSS declarations copied.");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
