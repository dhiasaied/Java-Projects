package com.devdhia.focustimer;

import java.util.function.IntConsumer;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Region;
import javafx.scene.paint.Color;
import javafx.scene.shape.ArcType;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** A 60-minute dial. The wedge shows the remaining time and is dragged to set the duration. */
public class DialView extends Region {

    private static final Color PAPER = Color.web("#FFF1DC");

    private final Canvas canvas = new Canvas();
    private double minutes;
    private Color wedge = Color.web("#C93A26");
    private boolean locked;

    public DialView(IntConsumer onSet) {
        getChildren().add(canvas);
        setMinSize(260, 260);
        setPrefSize(460, 460);
        javafx.event.EventHandler<javafx.scene.input.MouseEvent> handler = e -> {
            if (locked) {
                return;
            }
            double angle = Math.toDegrees(Math.atan2(e.getX() - getWidth() / 2, getHeight() / 2 - e.getY()));
            int value = (int) Math.round(((angle + 360) % 360) / 6);
            onSet.accept(value == 0 ? 60 : value);
        };
        setOnMousePressed(handler);
        setOnMouseDragged(handler);
    }

    public void show(double remainingMinutes, Color color, boolean isLocked) {
        minutes = remainingMinutes;
        wedge = color;
        locked = isLocked;
        setCursor(locked ? Cursor.DEFAULT : Cursor.HAND);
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
        double radius = Math.min(w, h) / 2 - 4;
        if (radius <= 0) {
            return;
        }
        double cx = w / 2;
        double cy = h / 2;
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(PAPER);
        g.fillOval(cx - radius, cy - radius, radius * 2, radius * 2);

        Color ink = Color.web("#3A1610");
        g.setStroke(ink);
        g.setFill(ink);
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.CENTER);
        g.setFont(Font.font("Trebuchet MS", FontWeight.BOLD, radius * 0.095));
        for (int i = 0; i < 60; i++) {
            double a = Math.toRadians(i * 6 - 90);
            boolean major = i % 5 == 0;
            double outer = radius * 0.8;
            double inner = radius * (major ? 0.73 : 0.765);
            g.setLineWidth(major ? 3 : 1.4);
            g.strokeLine(cx + Math.cos(a) * inner, cy + Math.sin(a) * inner,
                    cx + Math.cos(a) * outer, cy + Math.sin(a) * outer);
            if (major) {
                g.fillText(String.valueOf(i == 0 ? 60 : i), cx + Math.cos(a) * radius * 0.89,
                        cy + Math.sin(a) * radius * 0.89);
            }
        }
        double r = radius * 0.7;
        g.setFill(wedge);
        if (minutes >= 60) {
            g.fillOval(cx - r, cy - r, r * 2, r * 2);
        } else {
            g.fillArc(cx - r, cy - r, r * 2, r * 2, 90 - minutes * 6, minutes * 6, ArcType.ROUND);
        }
        g.setFill(ink);
        g.fillOval(cx - radius * 0.07, cy - radius * 0.07, radius * 0.14, radius * 0.14);
    }
}
