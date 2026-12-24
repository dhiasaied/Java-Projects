package com.devdhia.sortingvisualizer;

import java.util.Locale;
import javafx.geometry.Pos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;

/** One algorithm of the race: selector, bars and counters. */
public class LaneView extends VBox {

    static final Color BAR = Color.web("#E9C46A");
    static final Color COMPARE = Color.web("#5CC8E8");
    static final Color MOVE = Color.web("#FF7A66");
    static final Color SORTED = Color.web("#7FD6A2");

    private final ComboBox<Algorithm> selector = new ComboBox<>();
    private final Label description = new Label();
    private final Label counters = new Label();
    private final Canvas canvas = new Canvas();
    private Playback playback;

    public LaneView(String id, Algorithm initial, Runnable onChange) {
        setSpacing(8);
        selector.setId(id);
        selector.getItems().addAll(Algorithm.values());
        selector.setValue(initial);
        selector.valueProperty().addListener((o, a, b) -> onChange.run());
        description.getStyleClass().add("muted");
        description.setMinWidth(0);
        counters.setId(id + "-counters");
        counters.getStyleClass().add("counters");
        HBox head = new HBox(14, selector, description);
        head.setAlignment(Pos.CENTER_LEFT);
        Pane chart = new Pane(canvas) {
            @Override
            protected void layoutChildren() {
                canvas.setWidth(getWidth());
                canvas.setHeight(getHeight());
                draw();
            }
        };
        chart.setMinHeight(90);
        chart.setPrefHeight(200);
        VBox.setVgrow(chart, Priority.ALWAYS);
        getChildren().addAll(head, chart, counters);
    }

    public void load(int[] values) {
        Algorithm algorithm = selector.getValue();
        playback = new Playback(values, algorithm.record(values));
        description.setText(algorithm.description() + " Average: " + algorithm.average() + ".");
        draw();
    }

    public int length() {
        return playback.length();
    }

    public void seek(int position) {
        playback.seek(position);
        draw();
    }

    private void draw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        if (playback == null || w <= 0) {
            return;
        }
        counters.setText(String.format(Locale.ENGLISH, "%,d comparisons   %,d moves%s", playback.comparisons(),
                playback.moves(), playback.isFinished() ? "   Sorted" : ""));
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        int n = playback.size();
        double slot = w / n;
        double gap = slot > 6 ? 2 : slot > 3 ? 1 : 0;
        Step step = playback.current();
        for (int i = 0; i < n; i++) {
            boolean active = step != null && (step.a() == i || step.b() == i);
            g.setFill(playback.isFinished() ? SORTED
                    : !active ? BAR : step.kind() == Step.Kind.COMPARE ? COMPARE : MOVE);
            double height = Math.max(2, playback.value(i) / (double) n * h);
            g.fillRect(i * slot, h - height, slot - gap, height);
        }
    }
}
