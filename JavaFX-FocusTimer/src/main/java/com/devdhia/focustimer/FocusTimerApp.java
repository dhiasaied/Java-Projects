package com.devdhia.focustimer;

import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.Map;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.CheckBox;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.ToggleButton;
import javafx.scene.control.ToggleGroup;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/** Connects {@link FocusTimer} to the dial, the buttons and the session log. */
public class FocusTimerApp extends Application {

    private static final DateTimeFormatter TIME = DateTimeFormatter.ofPattern("HH:mm");

    private final FocusTimer timer = new FocusTimer();
    private final DialView dial = new DialView(minutes -> {
        timer.setMinutes(minutes);
        refresh();
    });
    private final Label clock = new Label();
    private final Label hint = new Label();
    private final Label count = new Label();
    private final TextField task = new TextField();
    private final Button startPause = new Button();
    private final Button reset = new Button("Reset");
    private final CheckBox sound = new CheckBox("Play a sound at the end");
    private final VBox log = new VBox(10);
    private final Map<Phase, ToggleButton> tabs = new EnumMap<>(Phase.class);
    private HBox root;
    private Stage stage;
    private long lastFrame;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        HBox.setHgrow(dial, Priority.ALWAYS);
        root = new HBox(44, dial, buildPanel());
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("app");

        Scene scene = new Scene(root, 960, 620);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (task.isFocused()) {
                return;
            }
            if (e.getCode() == KeyCode.SPACE) {
                startPause.fire();
                e.consume();
            } else if (!timer.isStarted() && (e.getCode() == KeyCode.UP || e.getCode() == KeyCode.DOWN)) {
                timer.setMinutes(timer.minutes() + (e.getCode() == KeyCode.UP ? 1 : -1));
                refresh();
                e.consume();
            }
        });
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setMinWidth(780);
        stage.setMinHeight(560);
        stage.setScene(scene);
        refresh();
        stage.show();
        startPause.requestFocus();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                long elapsed = (now - lastFrame) / 1_000_000;
                if (elapsed < 100) {
                    return;
                }
                lastFrame = now;
                if (timer.isRunning()) {
                    tick(elapsed);
                }
            }
        }.start();
        lastFrame = System.nanoTime();
    }

    private VBox buildPanel() {
        ToggleGroup group = new ToggleGroup();
        HBox tabBar = new HBox(4);
        for (Phase phase : Phase.values()) {
            ToggleButton tab = new ToggleButton(phase.label());
            tab.setId("phase-" + phase.name().toLowerCase());
            tab.setToggleGroup(group);
            tab.setOnAction(e -> {
                timer.select(phase);
                refresh();
            });
            tabs.put(phase, tab);
            tabBar.getChildren().add(tab);
        }
        clock.setId("clock");
        clock.getStyleClass().add("clock");
        hint.getStyleClass().add("hint");
        hint.setWrapText(true);
        task.setId("task");
        task.setPromptText("What are you working on?");

        startPause.setId("start");
        startPause.getStyleClass().add("primary");
        startPause.setPrefWidth(130);
        startPause.setOnAction(e -> {
            if (timer.isRunning()) {
                timer.pause();
            } else {
                lastFrame = System.nanoTime();
                timer.start();
            }
            refresh();
        });
        reset.setId("reset");
        reset.setOnAction(e -> {
            timer.reset();
            refresh();
        });
        Button skip = new Button("Skip");
        skip.setId("skip");
        skip.setOnAction(e -> {
            timer.skip();
            refresh();
        });
        HBox actions = new HBox(10, startPause, reset, skip);
        sound.setSelected(true);

        count.setId("count");
        count.getStyleClass().add("count");
        Label empty = new Label("Finished focus intervals appear here.");
        empty.getStyleClass().add("hint");
        log.getChildren().add(empty);
        ScrollPane scroll = new ScrollPane(log);
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        VBox panel = new VBox(16, tabBar, new VBox(-4, clock, hint), task, actions, sound, count, scroll);
        panel.getStyleClass().add("panel");
        panel.setMinWidth(330);
        panel.setPrefWidth(350);
        panel.setMaxWidth(380);
        return panel;
    }

    private void tick(long elapsed) {
        int duration = timer.minutes();
        Phase finished = timer.advance(elapsed);
        if (finished != null) {
            if (finished == Phase.FOCUS) {
                addToLog(duration);
            }
            if (sound.isSelected()) {
                Chime.play();
            }
            stage.toFront();
        }
        refresh();
    }

    private void addToLog(int minutes) {
        if (timer.completedFocus() == 1) {
            log.getChildren().clear();
        }
        String name = task.getText().isBlank() ? "Untitled focus" : task.getText().strip();
        Label entry = new Label(name);
        entry.getStyleClass().add("entry");
        entry.setWrapText(true);
        Label detail = new Label("Finished at " + TIME.format(LocalTime.now()) + ", " + minutes + " min");
        detail.getStyleClass().add("hint");
        log.getChildren().add(0, new VBox(entry, detail));
    }

    private void refresh() {
        Phase phase = timer.phase();
        tabs.get(phase).setSelected(true);
        root.getStyleClass().setAll("root", "app", phase == Phase.FOCUS ? "focus" : "break");
        String text = FocusTimer.clock(timer.remainingMillis());
        clock.setText(text);
        stage.setTitle(text + " " + phase.label() + " | Focus Timer");
        startPause.setText(timer.isRunning() ? "Pause" : timer.isStarted() ? "Resume" : "Start");
        reset.setDisable(!timer.isStarted());
        hint.setText(timer.isStarted() ? "Reset to change the duration." : "Drag the dial to set the duration.");
        int done = timer.completedFocus();
        count.setText(done == 1 ? "1 focus interval completed" : done + " focus intervals completed");
        dial.show(timer.remainingMillis() / 60_000.0, Color.web(phase == Phase.FOCUS ? "#C93A26" : "#1E7A74"),
                timer.isStarted());
    }

    public static void main(String[] args) {
        launch(args);
    }
}
