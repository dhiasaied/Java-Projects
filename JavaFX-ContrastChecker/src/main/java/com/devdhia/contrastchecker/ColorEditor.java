package com.devdhia.contrastchecker;

import javafx.geometry.Pos;
import javafx.scene.control.Label;
import javafx.scene.control.Slider;
import javafx.scene.control.TextField;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Edits one colour through a hexadecimal field and three HSL sliders. */
public class ColorEditor extends VBox {

    private final TextField hex = new TextField();
    private final Region swatch = new Region();
    private final Slider hue = new Slider(0, 360, 0);
    private final Slider saturation = new Slider(0, 100, 0);
    private final Slider lightness = new Slider(0, 100, 0);
    private final Runnable onChange;
    private Rgb color;
    private boolean updating;

    public ColorEditor(String title, String id, Rgb initial, Runnable onChange) {
        this.onChange = onChange;
        setSpacing(10);
        Label label = new Label(title);
        label.getStyleClass().add("editor-title");
        hex.setId(id);
        hex.getStyleClass().add("hex");
        hex.setPrefColumnCount(8);
        label.setLabelFor(hex);
        swatch.getStyleClass().add("swatch");
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox top = new HBox(10, label, spacer, swatch, hex);
        top.setAlignment(Pos.CENTER_LEFT);

        GridPane sliders = new GridPane();
        sliders.setHgap(12);
        sliders.setVgap(6);
        addSlider(sliders, 0, "Hue", hue);
        addSlider(sliders, 1, "Saturation", saturation);
        addSlider(sliders, 2, "Lightness", lightness);
        getChildren().addAll(top, sliders);

        hex.textProperty().addListener((o, a, b) -> {
            if (updating) {
                return;
            }
            hex.getStyleClass().remove("invalid");
            Rgb.parse(b).ifPresentOrElse(value -> {
                color = value;
                syncSliders();
                onChange.run();
            }, () -> hex.getStyleClass().add("invalid"));
        });
        hex.focusedProperty().addListener((o, a, focused) -> {
            if (!focused) {
                set(color);
            }
        });
        set(initial);
    }

    public Rgb get() {
        return color;
    }

    public void set(Rgb value) {
        color = value;
        updating = true;
        hex.setText(value.hex());
        hex.getStyleClass().remove("invalid");
        updating = false;
        syncSliders();
        onChange.run();
    }

    private void addSlider(GridPane grid, int row, String name, Slider slider) {
        Label label = new Label(name);
        label.setLabelFor(slider);
        label.setMinWidth(Region.USE_PREF_SIZE);
        GridPane.setHgrow(slider, Priority.ALWAYS);
        grid.addRow(row, label, slider);
        slider.valueProperty().addListener((o, a, b) -> {
            if (updating) {
                return;
            }
            color = Rgb.fromHsl(hue.getValue(), saturation.getValue() / 100, lightness.getValue() / 100);
            updating = true;
            hex.setText(color.hex());
            hex.getStyleClass().remove("invalid");
            updating = false;
            paintSwatch();
            onChange.run();
        });
    }

    private void syncSliders() {
        double[] hsl = color.toHsl();
        updating = true;
        // Greys have no hue, so the sliders keep their last position.
        if (hsl[1] > 0) {
            hue.setValue(hsl[0]);
        }
        saturation.setValue(hsl[1] * 100);
        lightness.setValue(hsl[2] * 100);
        updating = false;
        paintSwatch();
    }

    private void paintSwatch() {
        swatch.setStyle("-fx-background-color: " + color.hex() + ";");
    }
}
