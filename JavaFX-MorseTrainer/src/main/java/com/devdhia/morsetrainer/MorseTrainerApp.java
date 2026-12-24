package com.devdhia.morsetrainer;

import java.util.List;
import java.util.Map;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.input.MouseEvent;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Two modes share the tape: sending typed text, and keying signs by hand. */
public class MorseTrainerApp extends Application {

    private static final String[] WORDS = {"SOS", "RADIO", "TEA", "NIGHT", "SHIP", "SIGNAL", "HELLO", "NORTH", "MAST",
        "ANTENNA", "STORM", "HARBOR", "TIDE", "LAMP", "CODE", "MESSAGE"};

    private final Sounder sounder = new Sounder();
    private final Keyer keyer = new Keyer(Morse.dotMillis(12));
    private final Random random = new Random();
    private final TapeView tape = new TapeView();
    private final TextField message = new TextField("Meet me at the harbor");
    private final Label code = new Label();
    private final Label decoded = new Label();
    private final Label target = new Label();
    private final Label feedback = new Label();
    private final Label status = new Label();
    private final Button play = new Button("Play");
    private final Button key = new Button("Hold to key");
    private final Slider speed = new Slider(5, 30, 12);
    private final Slider pitch = new Slider(400, 900, 600);
    private final Label speedLabel = new Label();
    private final Label pitchLabel = new Label();
    private final ToggleButton sendMode = new ToggleButton("Send text");
    private final ToggleButton keyMode = new ToggleButton("Practise keying");
    private String word = "SOS";
    private boolean solved;

    @Override
    public void start(Stage stage) {
        Label title = new Label("Morse Trainer");
        title.getStyleClass().add("app-title");
        VBox sendPane = buildSendPane();
        VBox keyPane = buildKeyPane();
        ToggleGroup group = new ToggleGroup();
        for (ToggleButton mode : new ToggleButton[]{sendMode, keyMode}) {
            mode.setToggleGroup(group);
            mode.setFocusTraversable(false);
            mode.setOnAction(e -> {
                mode.setSelected(true);
                stopPlaying();
                sendPane.setVisible(sendMode.isSelected());
                keyPane.setVisible(keyMode.isSelected());
                refresh();
                if (keyMode.isSelected()) {
                    key.requestFocus();
                }
            });
        }
        keyMode.setId("key-mode");
        sendMode.setSelected(true);
        keyPane.setVisible(false);
        sendPane.managedProperty().bind(sendPane.visibleProperty());
        keyPane.managedProperty().bind(keyPane.visibleProperty());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(4, title, spacer, sendMode, keyMode);
        header.setAlignment(Pos.CENTER_LEFT);

        status.getStyleClass().add("muted");
        VBox top = new VBox(20, header, sendPane, keyPane);
        VBox bottom = new VBox(20, buildSettings(), status, buildChart());
        top.getStyleClass().add("section");
        bottom.getStyleClass().add("section");
        VBox root = new VBox(24, top, tape, bottom);
        root.getStyleClass().add("content");
        ScrollPane scroll = new ScrollPane(root);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);

        Scene scene = new Scene(scroll, 960, 720);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.ANY, this::handleSpace);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Morse Trainer");
        stage.setMinWidth(720);
        stage.setMinHeight(560);
        stage.setScene(scene);
        stage.focusedProperty().addListener((o, a, focused) -> {
            if (!focused) {
                keyUp();
            }
        });
        refresh();
        stage.show();
        message.requestFocus();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                if (keyMode.isSelected() && !keyer.isPressed()) {
                    String before = keyer.code();
                    keyer.pause(System.currentTimeMillis());
                    if (!before.equals(keyer.code())) {
                        refresh();
                    }
                }
            }
        }.start();
    }

    @Override
    public void stop() {
        sounder.stop();
        sounder.keyUp();
    }

    private VBox buildSendPane() {
        message.setId("message");
        message.getStyleClass().add("message");
        message.textProperty().addListener((o, a, b) -> {
            stopPlaying();
            refresh();
        });
        message.setOnAction(e -> play.fire());
        code.setId("code");
        code.getStyleClass().add("code");
        code.setWrapText(true);
        code.setMinHeight(Region.USE_PREF_SIZE);
        play.setId("play");
        play.getStyleClass().add("primary");
        play.setPrefWidth(100);
        play.setOnAction(e -> {
            if (sounder.isPlaying()) {
                stopPlaying();
                refresh();
            } else {
                startPlaying(Morse.signals(Morse.encode(message.getText())));
            }
        });
        HBox.setHgrow(message, Priority.ALWAYS);
        HBox row = new HBox(10, message, play);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(12, row, code);
    }

    private VBox buildKeyPane() {
        target.setId("target");
        target.getStyleClass().add("target");
        feedback.setId("feedback");
        feedback.getStyleClass().add("muted");
        decoded.setId("decoded");
        decoded.getStyleClass().add("decoded");
        decoded.setWrapText(true);
        key.setId("key");
        key.getStyleClass().addAll("primary", "key");
        key.addEventHandler(MouseEvent.MOUSE_PRESSED, e -> keyDown());
        key.addEventHandler(MouseEvent.MOUSE_RELEASED, e -> keyUp());
        Button clear = new Button("Clear");
        clear.setId("clear");
        clear.setOnAction(e -> {
            keyer.clear();
            solved = false;
            refresh();
            key.requestFocus();
        });
        Button next = new Button("Another word");
        next.setId("next-word");
        next.setOnAction(e -> {
            String previous = word;
            while (word.equals(previous)) {
                word = WORDS[random.nextInt(WORDS.length)];
            }
            keyer.clear();
            solved = false;
            refresh();
            key.requestFocus();
        });
        HBox row = new HBox(10, key, clear, next, feedback);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(12, target, row, decoded);
    }

    private HBox buildSettings() {
        speed.setId("speed");
        speed.valueProperty().addListener((o, a, b) -> {
            stopPlaying();
            refresh();
        });
        pitch.valueProperty().addListener((o, a, b) -> refresh());
        speed.setFocusTraversable(true);
        return new HBox(40, new VBox(4, speedLabel, speed), new VBox(4, pitchLabel, pitch));
    }

    private VBox buildChart() {
        FlowPane chart = new FlowPane(6, 6);
        for (Map.Entry<Character, String> entry : Morse.codes().entrySet()) {
            Button button = new Button(entry.getKey() + "  " + pretty(entry.getValue()));
            button.getStyleClass().add("letter");
            button.setFocusTraversable(false);
            button.setMnemonicParsing(false);
            button.setAccessibleText("Listen to " + entry.getKey());
            button.setOnAction(e -> startPlaying(Morse.signals(entry.getValue())));
            chart.getChildren().add(button);
        }
        Label title = new Label("Select a character to hear it");
        title.getStyleClass().add("chart-title");
        return new VBox(10, title, chart);
    }

    private void handleSpace(KeyEvent e) {
        if (!keyMode.isSelected() || e.getCode() != KeyCode.SPACE && !" ".equals(e.getCharacter())) {
            return;
        }
        if (e.getEventType() == KeyEvent.KEY_PRESSED) {
            keyDown();
        } else if (e.getEventType() == KeyEvent.KEY_RELEASED) {
            keyUp();
        }
        e.consume();
    }

    private void keyDown() {
        if (!keyer.isPressed()) {
            stopPlaying();
            keyer.press(System.currentTimeMillis());
            sounder.keyDown((int) pitch.getValue());
            key.getStyleClass().add("down");
        }
    }

    private void keyUp() {
        if (keyer.isPressed()) {
            keyer.release(System.currentTimeMillis());
            sounder.keyUp();
            key.getStyleClass().remove("down");
            refresh();
        }
    }

    private void startPlaying(List<Morse.Signal> signals) {
        if (signals.isEmpty()) {
            status.setText("Type at least one letter or digit.");
            return;
        }
        play.setText("Stop");
        status.setText("");
        sounder.play(signals, Morse.dotMillis((int) speed.getValue()), (int) pitch.getValue(),
                position -> Platform.runLater(() -> {
                    if (sounder.isPlaying()) {
                        tape.show(signals, position, false);
                    }
                }),
                silent -> Platform.runLater(() -> {
                    play.setText("Play");
                    if (silent) {
                        status.setText("No audio output is available on this computer.");
                    }
                    refresh();
                }));
    }

    private void stopPlaying() {
        sounder.stop();
        play.setText("Play");
    }

    private void refresh() {
        keyer.setDotMillis(Morse.dotMillis((int) speed.getValue()));
        speedLabel.setText("Speed: " + (int) speed.getValue() + " words per minute");
        pitchLabel.setText("Pitch: " + (int) pitch.getValue() + " Hz");
        if (sendMode.isSelected()) {
            String encoded = Morse.encode(message.getText());
            code.setText(encoded.isEmpty() ? "Type a message to see it in Morse code." : pretty(encoded));
            if (!sounder.isPlaying()) {
                tape.show(Morse.signals(encoded), -1, false);
            }
            return;
        }
        target.setText("Key the word " + word + "   " + pretty(Morse.encode(word)));
        String text = keyer.text();
        decoded.setText(text.isEmpty() ? "Hold Space or the button: short for a dot, long for a dash." : text);
        String letters = keyer.code().replaceFirst("(/ )$", "").strip();
        tape.show(Morse.signals(letters), -1, true);
        if (letters.equals(Morse.encode(word)) && keyer.code().endsWith(" ")) {
            solved = true;
        }
        feedback.setText(solved ? "Correct. Try another word."
                : !letters.isEmpty() && !Morse.encode(word).startsWith(letters) ? "Not a match. Clear and try again."
                : "");
    }

    private static String pretty(String code) {
        return code.replace('.', '•').replace('-', '−').replace(" / ", "   /   ");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
