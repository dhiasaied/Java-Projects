package com.devdhia.loanplanner;

import java.math.BigDecimal;
import java.util.List;
import java.util.function.Function;
import javafx.geometry.VPos;
import javafx.scene.canvas.Canvas;
import javafx.scene.canvas.GraphicsContext;
import javafx.scene.layout.Pane;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.TextAlignment;

/** Stacked columns showing how much of each year's payments is capital and how much is interest. */
public class YearChart extends Pane {

    static final Color CAPITAL = Color.web("#5C2A66");
    static final Color INTEREST = Color.web("#E0A526");

    private final Canvas canvas = new Canvas();
    private List<Payment> years = List.of();
    private Function<BigDecimal, String> format = BigDecimal::toPlainString;
    private int hovered = -1;

    public YearChart() {
        getChildren().add(canvas);
        setMinHeight(170);
        setPrefHeight(230);
        setOnMouseMoved(e -> {
            double slot = getWidth() / Math.max(1, years.size());
            int index = (int) (e.getX() / slot);
            if (index != hovered) {
                hovered = index;
                draw();
            }
        });
        setOnMouseExited(e -> {
            hovered = -1;
            draw();
        });
    }

    public void show(List<Payment> newYears, Function<BigDecimal, String> formatter) {
        years = newYears;
        format = formatter;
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
        if (years.isEmpty() || w <= 0) {
            return;
        }
        double top = 30;
        double base = h - 24;
        double max = years.stream().mapToDouble(p -> p.paid().doubleValue()).max().orElse(1);
        double slot = w / years.size();
        double bar = Math.min(54, slot * 0.72);
        int labelEvery = slot < 24 ? 5 : 1;
        g.setFont(Font.font("Candara", 13));
        g.setTextAlign(TextAlignment.CENTER);
        g.setTextBaseline(VPos.TOP);
        for (int i = 0; i < years.size(); i++) {
            Payment year = years.get(i);
            double x = i * slot + (slot - bar) / 2;
            double capital = year.capital().doubleValue() / max * (base - top);
            double interest = year.interest().doubleValue() / max * (base - top);
            g.setGlobalAlpha(hovered < 0 || hovered == i ? 1 : 0.35);
            g.setFill(CAPITAL);
            g.fillRect(x, base - capital, bar, capital);
            g.setFill(INTEREST);
            g.fillRect(x, base - capital - interest, bar, interest);
            g.setGlobalAlpha(1);
            if (year.period() == 1 || year.period() % labelEvery == 0) {
                g.setFill(Color.web("#5B4A5E"));
                g.fillText(String.valueOf(year.period()), x + bar / 2, base + 6);
            }
        }
        g.setTextAlign(TextAlignment.LEFT);
        g.setFill(Color.web("#2B1630"));
        g.setFont(Font.font("Candara", 14));
        if (hovered >= 0 && hovered < years.size()) {
            Payment year = years.get(hovered);
            g.fillText("Year " + year.period() + ": " + format.apply(year.capital()) + " capital, "
                    + format.apply(year.interest()) + " interest", 0, 2);
        } else {
            legend(g, 0, CAPITAL, "Capital");
            legend(g, 90, INTEREST, "Interest");
            g.fillText("Payments per year", 184, 2);
        }
    }

    private void legend(GraphicsContext g, double x, Color color, String text) {
        g.setFill(color);
        g.fillRect(x, 4, 12, 12);
        g.setFill(Color.web("#2B1630"));
        g.fillText(text, x + 18, 2);
    }
}
