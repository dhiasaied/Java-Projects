package com.devdhia.sortingvisualizer;

import java.util.Locale;
import java.util.Random;
import javafx.animation.AnimationTimer;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.scene.shape.Rectangle;
import javafx.stage.Stage;

/** Plays two algorithms on the same data, one operation each at a time. */
public class SortingVisualizerApp extends Application {

    private final Random random = new Random();
    private final LaneView first = new LaneView("lane-a", Algorithm.QUICK, this::restart);
    private final LaneView second = new LaneView("lane-b", Algorithm.INSERTION, this::restart);
    private final Slider timeline = new Slider();
    private final Slider speed = new Slider(0, 3.3, 1.8);
    private final Slider size = new Slider(10, 150, 60);
    private final ComboBox<Dataset> dataset = new ComboBox<>();
    private final Button play = new Button("Play");
    private final Label speedLabel = new Label();
    private final Label sizeLabel = new Label();
    private final Label positionLabel = new Label();
    private int[] values = {};
    private boolean playing;
    private double pending;
    private long lastFrame;

    @Override
    public void start(Stage stage) {
        VBox.setVgrow(first, Priority.ALWAYS);
        VBox.setVgrow(second, Priority.ALWAYS);
        VBox root = new VBox(18, buildHeader(), first, second, buildControls());
        root.getStyleClass().add("app");

        Scene scene = new Scene(root, 1080, 760);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, e -> {
            if (e.getCode() == KeyCode.SPACE) {
                play.fire();
                e.consume();
            }
        });
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Sorting Visualizer");
        stage.setMinWidth(910);
        stage.setMinHeight(600);
        stage.setScene(scene);
        newData();
        stage.show();
        play.requestFocus();

        new AnimationTimer() {
            @Override
            public void handle(long now) {
                double seconds = Math.min(0.1, (now - lastFrame) / 1e9);
                lastFrame = now;
                if (playing) {
                    advance(seconds);
                }
            }
        }.start();
    }

    private HBox buildHeader() {
        Label title = new Label("Sorting Visualizer");
        title.getStyleClass().add("app-title");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(18, title, spacer, legend(LaneView.COMPARE, "Comparing"),
                legend(LaneView.MOVE, "Moving"), legend(LaneView.SORTED, "Sorted"));
        header.setAlignment(Pos.CENTER_LEFT);
        return header;
    }

    private static HBox legend(Color color, String text) {
        HBox box = new HBox(7, new Rectangle(13, 13, color), new Label(text));
        box.setAlignment(Pos.CENTER_LEFT);
        return box;
    }

    private VBox buildControls() {
        timeline.setId("timeline");
        timeline.setBlockIncrement(1);
        timeline.valueProperty().addListener((o, a, b) -> show(b.intValue()));
        timeline.setOnMousePressed(e -> setPlaying(false));
        HBox.setHgrow(timeline, Priority.ALWAYS);
        positionLabel.setId("position");
        positionLabel.setMinWidth(150);
        positionLabel.setAlignment(Pos.CENTER_RIGHT);
        HBox timeRow = new HBox(14, timeline, positionLabel);
        timeRow.setAlignment(Pos.CENTER_LEFT);

        play.setId("play");
        play.getStyleClass().add("primary");
        play.setMinWidth(90);
        play.setOnAction(e -> {
            if (!playing && timeline.getValue() >= timeline.getMax()) {
                timeline.setValue(0);
            }
            setPlaying(!playing);
        });
        Button back = new Button("Step back");
        back.setId("back");
        back.setOnAction(e -> step(-1));
        Button forward = new Button("Step forward");
        forward.setId("forward");
        forward.setOnAction(e -> step(1));
        Button shuffle = new Button("New data");
        shuffle.setId("new-data");
        shuffle.setOnAction(e -> newData());
        for (Button button : new Button[]{back, forward, shuffle}) {
            button.setMinWidth(Region.USE_PREF_SIZE);
        }
        dataset.setId("dataset");
        dataset.getItems().addAll(Dataset.values());
        dataset.setValue(Dataset.SHUFFLED);
        dataset.valueProperty().addListener((o, a, b) -> newData());
        dataset.setMinWidth(134);

        speed.setId("speed");
        speed.valueProperty().addListener((o, a, b) -> updateLabels());
        size.setId("size");
        size.valueProperty().addListener((o, a, b) -> {
            if (a.intValue() != b.intValue()) {
                newData();
            }
        });
        updateLabels();
        speedLabel.setMinWidth(150);
        sizeLabel.setMinWidth(90);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox row = new HBox(10, play, back, forward, spacer, new VBox(2, speedLabel, speed),
                new VBox(2, sizeLabel, size), dataset, shuffle);
        row.setAlignment(Pos.CENTER_LEFT);
        return new VBox(14, timeRow, row);
    }

    private void updateLabels() {
        speedLabel.setText(String.format(Locale.ENGLISH, "%,d steps per second", stepsPerSecond()));
        sizeLabel.setText((int) size.getValue() + " values");
    }

    private int stepsPerSecond() {
        return (int) Math.round(Math.pow(10, speed.getValue()));
    }

    private void newData() {
        values = dataset.getValue().create((int) size.getValue(), random);
        updateLabels();
        restart();
    }

    private void restart() {
        setPlaying(false);
        first.load(values);
        second.load(values);
        timeline.setMax(Math.max(1, Math.max(first.length(), second.length())));
        timeline.setValue(0);
        show(0);
    }

    private void show(int position) {
        first.seek(position);
        second.seek(position);
        positionLabel.setText(String.format(Locale.ENGLISH, "Step %,d of %,d", position, (int) timeline.getMax()));
    }

    private void step(int amount) {
        setPlaying(false);
        timeline.setValue(Math.floor(timeline.getValue()) + amount);
    }

    private void advance(double seconds) {
        pending += seconds * stepsPerSecond();
        int whole = (int) pending;
        if (whole > 0) {
            pending -= whole;
            timeline.setValue(Math.floor(timeline.getValue()) + whole);
        }
        if (timeline.getValue() >= timeline.getMax()) {
            setPlaying(false);
        }
    }

    private void setPlaying(boolean value) {
        playing = value;
        pending = 0;
        play.setText(playing ? "Pause" : "Play");
    }

    public static void main(String[] args) {
        launch(args);
    }
}
