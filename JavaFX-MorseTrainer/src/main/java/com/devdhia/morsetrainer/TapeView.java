package com.devdhia.morsetrainer;

import java.util.List;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;

/** Paper tape showing a message as printed marks. It scrolls when the message is longer than the window. */
public class TapeView extends Pane {

    private static final Color PAPER = Color.web("#EFE3C2");
    private static final Color INK = Color.web("#23301F");
    private static final Color PLAYED = Color.web("#A8401C");

    private final Canvas canvas = new Canvas();
    private List<Morse.Signal> signals = List.of();
    private double position = -1;
    private boolean followEnd;

    public TapeView() {
        getChildren().add(canvas);
        setMinHeight(104);
        setPrefHeight(104);
        setMaxHeight(104);
    }

    /**
     * @param newPosition playback position in dots, or a negative value when idle
     * @param showEnd     keeps the last mark visible, used while keying
     */
    public void show(List<Morse.Signal> newSignals, double newPosition, boolean showEnd) {
        signals = newSignals;
        position = newPosition;
        followEnd = showEnd;
        draw();
    }

    @Override
    protected void layoutChildren() {
        canvas.setWidth(getWidth());
        canvas.setHeight(getHeight());
        draw();
    }

    private void draw() {
        double w = canvas.getWidth();
        double h = canvas.getHeight();
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(PAPER);
        g.fillRect(0, 0, w, h);
        g.setFill(Color.web("#2E3A2C"));
        for (double x = 14; x < w; x += 28) {
            g.fillOval(x, 8, 7, 7);
            g.fillOval(x, h - 15, 7, 7);
        }
        double unit = 11;
        double margin = 40;
        double total = signals.stream().mapToInt(Morse.Signal::units).sum() * unit;
        double focus = followEnd ? total : Math.max(0, position) * unit;
        double shift = Math.max(0, Math.min(total + 2 * margin - w, focus - w * 0.6));
        double at = 0;
        for (Morse.Signal signal : signals) {
            double x = margin + at * unit - shift;
            double width = signal.units() * unit;
            if (signal.on() && x + width > 0 && x < w) {
                g.setFill(at < position ? PLAYED : INK);
                g.fillRoundRect(x, h / 2 - 7, width, 14, 14, 14);
            }
            at += signal.units();
        }
    }
}
