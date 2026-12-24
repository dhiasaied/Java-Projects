package com.devdhia.unitconverter;

import java.util.function.DoubleConsumer;
import javafx.geometry.VPos;
import javafx.scene.Cursor;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/**
 * A ruler with the source unit on its top edge and the target unit on its bottom edge.
 * Dragging the ruler sideways changes the value under the fixed cursor.
 */
public class RulerView extends Pane {

    private static final Color INK = Color.web("#16211C");
    private static final Color BODY = Color.web("#F5C84C");
    private static final Color CURSOR = Color.web("#D9431E");

    private final Canvas canvas = new Canvas();
    private final DoubleConsumer onDrag;
    private Unit from;
    private Unit to;
    private double value;
    private double span = 20;
    private double dragX;
    private double dragValue;

    public RulerView(DoubleConsumer onDrag) {
        this.onDrag = onDrag;
        getChildren().add(canvas);
        setMinHeight(170);
        setPrefHeight(190);
        setCursor(Cursor.H_RESIZE);
        setOnMousePressed(e -> {
            dragX = e.getX();
            dragValue = value;
        });
        setOnMouseDragged(e -> {
            double next = dragValue - (e.getX() - dragX) * span / Math.max(1, getWidth());
            double snap = Converter.tickStep(span, 200);
            this.onDrag.accept(Math.round(next / snap) * snap);
        });
    }

    /** @param rescale false while dragging, so the scale does not jump under the pointer */
    public void show(double newValue, Unit newFrom, Unit newTo, boolean rescale) {
        value = newValue;
        from = newFrom;
        to = newTo;
        if (rescale) {
            span = 2 * Math.pow(10, Math.ceil(Math.log10(Math.max(1, Math.abs(newValue)))));
        }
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
        if (from == null || w <= 0 || h <= 0) {
            return;
        }
        GraphicsContext g = canvas.getGraphicsContext2D();
        g.clearRect(0, 0, w, h);
        g.setFill(BODY);
        g.fillRect(0, 14, w, h - 28);
        g.setTextAlign(TextAlignment.CENTER);
        g.setFill(INK);
        g.setStroke(INK);

        drawScale(g, w, 14, 1, value, span);

        double targetValue = Converter.convert(value, from, to);
        double targetSpan = Math.abs(Converter.convert(value + span, from, to) - targetValue);
        drawScale(g, w, h - 14, -1, targetValue, targetSpan);

        g.setFont(Font.font("Bahnschrift", 13));
        g.setTextAlign(TextAlignment.LEFT);
        g.setTextBaseline(VPos.CENTER);
        g.fillText(from.symbol(), 12, h / 2 - 12);
        g.fillText(to.symbol(), 12, h / 2 + 12);

        g.setStroke(CURSOR);
        g.setLineWidth(3);
        g.strokeLine(w / 2, 0, w / 2, h);
    }

    private void drawScale(GraphicsContext g, double w, double edge, int direction, double centre, double range) {
        if (range <= 0 || !Double.isFinite(range)) {
            return;
        }
        double major = Converter.tickStep(range, 9);
        double minor = major / 10;
        long first = (long) Math.ceil((centre - range / 2) / minor);
        long last = (long) Math.floor((centre + range / 2) / minor);
        g.setLineWidth(1.4);
        g.setFont(Font.font("Bahnschrift", 15));
        g.setTextBaseline(direction > 0 ? VPos.TOP : VPos.BOTTOM);
        for (long i = first; i <= last; i++) {
            double x = w / 2 + (i * minor - centre) / range * w;
            double length = i % 10 == 0 ? 26 : i % 5 == 0 ? 18 : 10;
            g.strokeLine(x, edge, x, edge + direction * length);
            if (i % 10 == 0 && x > 44) {
                g.fillText(Converter.format(i * minor), x, edge + direction * 31);
            }
        }
    }
}
