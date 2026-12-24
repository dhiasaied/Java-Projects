package com.devdhia.typingtrainer;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.text.Text;
import javafx.scene.text.TextFlow;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Shows the passage, listens to the keyboard and reports the result. */
public class TypingTrainerApp extends Application {

    private final ComboBox<Passages.Passage> passages = new ComboBox<>();
    private final ComboBox<KeyboardLayout> layouts = new ComboBox<>();
    private final TextFlow passage = new TextFlow();
    private final KeyboardView keyboard = new KeyboardView();
    private final Label speed = new Label();
    private final Label accuracy = new Label();
    private final Label time = new Label();
    private final Label message = new Label();
    private final Label best = new Label();
    private final List<Integer> results = new ArrayList<>();
    private TypingSession session;

    @Override
    public void start(Stage stage) {
        passage.setId("passage");
        passage.getStyleClass().add("passage");
        passage.setFocusTraversable(true);
        passage.setOnMouseClicked(e -> passage.requestFocus());
        passage.setOnKeyTyped(this::handleTyped);
        passage.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.BACK_SPACE) {
                session.backspace();
                refresh();
                e.consume();
            } else if (e.getCode() == KeyCode.ENTER && session.isFinished()) {
                nextPassage();
                e.consume();
            }
        });
        message.setId("message");
        message.getStyleClass().add("message");
        message.setWrapText(true);
        message.setMinHeight(44);
        message.setAlignment(Pos.TOP_LEFT);
        VBox.setVgrow(keyboard, Priority.ALWAYS);

        VBox root = new VBox(20, buildHeader(), buildFigures(), passage, message, keyboard);
        root.getStyleClass().add("app");
        Scene scene = new Scene(root, 980, 740);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                restart();
                e.consume();
            }
        });
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Typing Trainer");
        stage.setMinWidth(760);
        stage.setMinHeight(660);
        stage.setScene(scene);
        restart();
        stage.show();
        passage.requestFocus();

        Timeline clock = new Timeline(new KeyFrame(Duration.millis(250), e -> {
            if (session.isStarted() && !session.isFinished()) {
                updateFigures();
            }
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private HBox buildHeader() {
        Label title = new Label("Typing Trainer");
        title.getStyleClass().add("app-title");
        passages.setId("passages");
        passages.getItems().addAll(Passages.ALL);
        passages.setValue(Passages.ALL.get(0));
        passages.valueProperty().addListener((o, a, b) -> restart());
        layouts.setId("layouts");
        layouts.getItems().addAll(KeyboardLayout.values());
        layouts.setValue(KeyboardLayout.QWERTY);
        layouts.valueProperty().addListener((o, a, b) -> {
            refresh();
            passage.requestFocus();
        });
        Button restart = new Button("Restart");
        restart.setId("restart");
        restart.setOnAction(e -> restart());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(10, title, spacer, passages, layouts, restart);
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private HBox buildFigures() {
        speed.setId("speed");
        accuracy.setId("accuracy");
        for (Label label : new Label[]{speed, accuracy, time, best}) {
            label.getStyleClass().add("figure");
        }
        HBox box = new HBox(38, speed, accuracy, time, best);
        box.setAlignment(Pos.BASELINE_LEFT);
        return box;
    }

    private void nextPassage() {
        int next = (passages.getItems().indexOf(passages.getValue()) + 1) % passages.getItems().size();
        passages.setValue(passages.getItems().get(next));
    }

    private void restart() {
        session = new TypingSession(passages.getValue().text());
        passage.getChildren().clear();
        for (char c : session.text().toCharArray()) {
            Text letter = new Text(String.valueOf(c));
            letter.getStyleClass().add("letter");
            passage.getChildren().add(letter);
        }
        message.setText("Start typing when you are ready. Press Escape to restart.");
        refresh();
        passage.requestFocus();
    }

    private void handleTyped(KeyEvent e) {
        String character = e.getCharacter();
        if (character.length() != 1 || character.charAt(0) < ' ' || character.charAt(0) == 127
                || e.isControlDown() && !e.isAltDown() || e.isMetaDown() || session.isFinished()) {
            return;
        }
        session.type(character.charAt(0), System.currentTimeMillis());
        if (session.position() == 1) {
            message.setText("");
        }
        if (session.isFinished()) {
            finish();
        }
        refresh();
        e.consume();
    }

    private void finish() {
        int result = session.wordsPerMinute(0);
        results.add(result);
        String missed = session.misses().entrySet().stream()
                .sorted(Map.Entry.<Character, Integer>comparingByValue().reversed()).limit(3)
                .map(entry -> entry.getKey() == ' ' ? "Space" : String.valueOf(entry.getKey()).toUpperCase())
                .collect(Collectors.joining(", "));
        message.setText(missed.isEmpty() ? "No mistake. Press Enter for the next passage."
                : "Keys to practise: " + missed + ". Press Enter for the next passage.");
    }

    private void refresh() {
        for (int i = 0; i < passage.getChildren().size(); i++) {
            var classes = passage.getChildren().get(i).getStyleClass();
            String state = i > session.position() ? "waiting" : i == session.position() ? "current"
                    : session.isCorrect(i) ? "correct" : "wrong";
            if (!classes.contains(state)) {
                classes.setAll("letter", state);
                Text letter = (Text) passage.getChildren().get(i);
                // A missed space would otherwise be invisible.
                letter.setUnderline(state.equals("current") || state.equals("wrong"));
            }
        }
        char next = session.isFinished() ? 0 : session.text().charAt(session.position());
        keyboard.show(layouts.getValue(), session.misses(), next);
        updateFigures();
    }

    private void updateFigures() {
        long now = System.currentTimeMillis();
        speed.setText(session.wordsPerMinute(now) + " words per minute");
        accuracy.setText(session.accuracy() + "% accuracy");
        long seconds = session.elapsedMillis(now) / 1000;
        time.setText(String.format("%d:%02d", seconds / 60, seconds % 60));
        best.setText(results.isEmpty() ? "" : "Best " + results.stream().mapToInt(Integer::intValue).max().getAsInt());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
