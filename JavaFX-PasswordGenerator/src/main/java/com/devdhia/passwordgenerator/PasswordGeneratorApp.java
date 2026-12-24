package com.devdhia.passwordgenerator;

import java.util.EnumMap;
import java.util.EnumSet;
import java.util.Map;
import java.util.Set;
import javafx.animation.FadeTransition;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.Clipboard;
import javafx.scene.input.ClipboardContent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Builds the interface. Secrets stay in memory and are never written to disk. */
public class PasswordGeneratorApp extends Application {

    private static final Duration CLIPBOARD_LIFETIME = Duration.seconds(30);

    private final PasswordGenerator generator = new PasswordGenerator();
    private final FlowPane tiles = new FlowPane(6, 6);
    private final Region meterFill = new Region();
    private final Label strengthLabel = new Label();
    private final Label strengthDetail = new Label();
    private final Label status = new Label();
    private final ToggleButton passwordMode = new ToggleButton("Password");
    private final ToggleButton phraseMode = new ToggleButton("Passphrase");
    private final Slider length = new Slider(8, 40, 18);
    private final Slider wordCount = new Slider(3, 10, 6);
    private final Label lengthLabel = new Label();
    private final Label wordLabel = new Label();
    private final CheckBox avoidLookAlikes = new CheckBox("Avoid look-alike characters (I, l, 1, O, 0, o)");
    private final ComboBox<String> separator = new ComboBox<>();
    private final Map<CharacterSet, CheckBox> families = new EnumMap<>(CharacterSet.class);
    private final PauseTransition clipboardTimer = new PauseTransition(CLIPBOARD_LIFETIME);
    private String secret = "";
    private String copied;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Password Generator");
        title.getStyleClass().add("app-title");

        ToggleGroup modes = new ToggleGroup();
        VBox passwordOptions = buildPasswordOptions();
        VBox phraseOptions = buildPhraseOptions();
        for (ToggleButton mode : new ToggleButton[]{passwordMode, phraseMode}) {
            mode.setToggleGroup(modes);
            mode.setOnAction(e -> {
                mode.setSelected(true);
                passwordOptions.setVisible(passwordMode.isSelected());
                phraseOptions.setVisible(phraseMode.isSelected());
                generate();
            });
        }
        passwordMode.setSelected(true);
        phraseMode.setId("phrase-mode");
        passwordOptions.managedProperty().bind(passwordOptions.visibleProperty());
        phraseOptions.managedProperty().bind(phraseOptions.visibleProperty());
        phraseOptions.setVisible(false);

        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(4, title, spacer, passwordMode, phraseMode);
        header.setAlignment(Pos.CENTER_LEFT);

        tiles.setId("tiles");
        tiles.setMinHeight(156);
        tiles.setAlignment(Pos.TOP_LEFT);

        Button again = new Button("Generate another");
        again.setId("generate");
        again.setOnAction(e -> generate());
        Button copy = new Button("Copy to clipboard");
        copy.setId("copy");
        copy.getStyleClass().add("primary");
        copy.setDefaultButton(true);
        copy.setOnAction(e -> copy());
        status.getStyleClass().add("status");
        HBox actions = new HBox(12, copy, again, status);
        actions.setAlignment(Pos.CENTER_LEFT);

        VBox content = new VBox(22, header, tiles, buildMeter(), actions, passwordOptions, phraseOptions);
        content.getStyleClass().add("content");
        ScrollPane scroll = new ScrollPane(content);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Scene scene = new Scene(scroll, 860, 680);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Password Generator");
        stage.setMinWidth(640);
        stage.setMinHeight(560);
        stage.setScene(scene);
        clipboardTimer.setOnFinished(e -> clearClipboard());
        generate();
        stage.show();
        copy.requestFocus();
    }

    @Override
    public void stop() {
        clearClipboard();
    }

    private VBox buildMeter() {
        meterFill.getStyleClass().add("meter-fill");
        StackPane meter = new StackPane(meterFill);
        meter.getStyleClass().add("meter");
        StackPane.setAlignment(meterFill, Pos.CENTER_LEFT);
        strengthLabel.setId("strength");
        strengthLabel.getStyleClass().add("strength");
        strengthDetail.getStyleClass().add("status");
        strengthDetail.setWrapText(true);
        meter.widthProperty().addListener((o, a, b) -> updateMeter());
        return new VBox(8, meter, strengthLabel, strengthDetail);
    }

    private VBox buildPasswordOptions() {
        length.setId("length");
        length.valueProperty().addListener((o, a, b) -> {
            if (a.intValue() != b.intValue()) {
                generate();
            }
        });
        GridPane grid = new GridPane();
        grid.setHgap(36);
        grid.setVgap(12);
        int index = 0;
        for (CharacterSet set : CharacterSet.values()) {
            CheckBox box = new CheckBox(set.label());
            box.setId("family-" + set.name().toLowerCase());
            box.setSelected(true);
            box.setOnAction(e -> {
                if (selectedFamilies().isEmpty()) {
                    box.setSelected(true);
                    status.setText("Keep at least one character family.");
                    return;
                }
                generate();
            });
            Region swatch = new Region();
            swatch.getStyleClass().addAll("swatch", set.name().toLowerCase());
            HBox row = new HBox(10, swatch, box);
            row.setAlignment(Pos.CENTER_LEFT);
            families.put(set, box);
            grid.add(row, index % 2, index / 2);
            index++;
        }
        avoidLookAlikes.setOnAction(e -> generate());
        return new VBox(14, lengthLabel, length, grid, avoidLookAlikes);
    }

    private VBox buildPhraseOptions() {
        wordCount.valueProperty().addListener((o, a, b) -> {
            if (a.intValue() != b.intValue()) {
                generate();
            }
        });
        separator.getItems().addAll("-", ".", "_", " ");
        separator.setValue("-");
        separator.valueProperty().addListener((o, a, b) -> generate());
        separator.setConverter(new javafx.util.StringConverter<>() {
            @Override
            public String toString(String value) {
                return switch (value) {
                    case "-" -> "Hyphen";
                    case "." -> "Full stop";
                    case "_" -> "Underscore";
                    default -> "Space";
                };
            }

            @Override
            public String fromString(String value) {
                return value;
            }
        });
        HBox row = new HBox(12, new Label("Separator"), separator);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(14, wordLabel, wordCount, row);
    }

    private Set<CharacterSet> selectedFamilies() {
        Set<CharacterSet> selected = EnumSet.noneOf(CharacterSet.class);
        families.forEach((set, box) -> {
            if (box.isSelected()) {
                selected.add(set);
            }
        });
        return selected;
    }

    private double entropy() {
        return passwordMode.isSelected()
                ? generator.passwordEntropy((int) length.getValue(), selectedFamilies(), avoidLookAlikes.isSelected())
                : generator.passphraseEntropy((int) wordCount.getValue());
    }

    private void generate() {
        int characters = (int) length.getValue();
        int words = (int) wordCount.getValue();
        lengthLabel.setText("Length: " + characters + " characters");
        wordLabel.setText("Length: " + words + " words");
        secret = passwordMode.isSelected()
                ? generator.password(characters, selectedFamilies(), avoidLookAlikes.isSelected())
                : generator.passphrase(words, separator.getValue());
        status.setText("");
        showTiles();
        Strength strength = Strength.of(entropy());
        strengthLabel.setText(strength.label() + ", " + Math.round(entropy()) + " bits");
        strengthDetail.setText("Average guessing time at 10 billion guesses per second: "
                + strength.guessingTime() + ".");
        meterFill.getStyleClass().setAll("meter-fill", strength.styleClass());
        updateMeter();
    }

    /** One tile per character for passwords, one tile per word for passphrases. */
    private void showTiles() {
        tiles.getChildren().clear();
        String[] parts = passwordMode.isSelected() ? secret.split("") : splitWords();
        for (int i = 0; i < parts.length; i++) {
            Label tile = new Label(parts[i].equals(" ") ? "␣" : parts[i]);
            tile.getStyleClass().add("tile");
            CharacterSet set = CharacterSet.of(parts[i].charAt(0));
            tile.getStyleClass().add(parts[i].length() > 1 ? "word" : set.name().toLowerCase());
            tile.setOpacity(0);
            FadeTransition fade = new FadeTransition(Duration.millis(160), tile);
            fade.setToValue(1);
            fade.setDelay(Duration.millis(i * 12L));
            fade.play();
            tiles.getChildren().add(tile);
        }
    }

    private String[] splitWords() {
        String mark = java.util.regex.Pattern.quote(separator.getValue());
        return secret.split("(?<=" + mark + ")|(?=" + mark + ")");
    }

    private void updateMeter() {
        double width = ((Region) meterFill.getParent()).getWidth();
        meterFill.setMaxWidth(width * Math.min(1, entropy() / 128));
    }

    private void copy() {
        ClipboardContent content = new ClipboardContent();
        content.putString(secret);
        Clipboard.getSystemClipboard().setContent(content);
        copied = secret;
        status.setText("Copied. The clipboard is cleared in 30 seconds.");
        clipboardTimer.playFromStart();
    }

    /** Clears the clipboard only when it still holds the copied secret. */
    private void clearClipboard() {
        if (copied == null) {
            return;
        }
        if (copied.equals(Clipboard.getSystemClipboard().getString())) {
            Clipboard.getSystemClipboard().clear();
            status.setText("Clipboard cleared.");
        }
        copied = null;
    }

    public static void main(String[] args) {
        launch(args);
    }
}
