package com.devdhia.typingtrainer;

import java.util.Map;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Keyboard drawing: the next key is blue and missed keys turn red, darker with each miss. */
public class KeyboardView extends Pane {

    private static final Color KEY = Color.web("#FFFFFF");
    private static final Color NEXT = Color.web("#2A6FDB");
    private static final Color INK = Color.web("#24282E");

    private final Canvas canvas = new Canvas();
    private KeyboardLayout layout = KeyboardLayout.QWERTY;
    private Map<Character, Integer> misses = Map.of();
    private char next;

    public KeyboardView() {
        getChildren().add(canvas);
        setMinHeight(190);
        setPrefHeight(230);
    }

    public void show(KeyboardLayout newLayout, Map<Character, Integer> newMisses, char nextKey) {
        layout = newLayout;
        misses = newMisses;
        next = Character.toLowerCase(nextKey);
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
        double gap = 6;
        double size = Math.min((w - 12 * gap) / 11.2, (h - 4 * gap) / 4);
        if (size <= 0) {
            return;
        }
        double left = (w - 11 * (size + gap)) / 2;
        String[] rows = layout.rows();
        for (int row = 0; row < rows.length; row++) {
            double x = left + row * size * 0.35;
            for (char c : rows[row].toCharArray()) {
                drawKey(g, x, row * (size + gap), size, size, c, String.valueOf(c).toUpperCase());
                x += size + gap;
            }
        }
        drawKey(g, left + 2.4 * size, 3 * (size + gap), size * 6, size, ' ', "Space");
    }

    private void drawKey(GraphicsContext g, double x, double y, double width, double height, char key, String text) {
        int count = misses.getOrDefault(key, 0);
        boolean isNext = key == next;
        g.setFill(isNext ? NEXT : count == 0 ? KEY
                : Color.web("#F6B8AE").interpolate(Color.web("#C2321C"), Math.min(1, (count - 1) / 4.0)));
        g.fillRoundRect(x, y, width, height, 10, 10);
        g.setFill(isNext || count > 3 ? Color.WHITE : INK);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(Font.font("Segoe UI", key == ' ' ? 13 : height * 0.38));
        g.fillText(text, x + width / 2, y + height / 2);
    }
}
