package com.devdhia.booklibrary;

import java.util.List;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Pane;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

/** Displays books as spines. Thickness follows the page count and colour follows the genre. */
public class ShelfView extends VBox {

    private static final double SHELF_HEIGHT = 196;
    private static final String[][] COLORS = {{"#C65B3C", "#FFFFFF"}, {"#E8E2D0", "#24302B"}, {"#D9A441", "#24302B"},
        {"#2F5F8A", "#FFFFFF"}, {"#7C2F45", "#FFFFFF"}, {"#A9C3A0", "#24302B"}, {"#5A4A78", "#FFFFFF"},
        {"#23262B", "#FFFFFF"}};

    private List<Book> books = List.of();
    private List<String> genres = List.of();
    private long selected;
    private Consumer<Book> onSelect = book -> { };
    private double laidOutWidth;

    public ShelfView() {
        setSpacing(20);
        widthProperty().addListener((o, a, b) -> {
            if (Math.abs(b.doubleValue() - laidOutWidth) > 1) {
                rebuild();
            }
        });
    }

    public void setOnSelect(Consumer<Book> action) {
        onSelect = action;
    }

    /** @param allGenres every genre of the library, so colours stay stable while filtering */
    public void show(List<Book> newBooks, List<String> allGenres, long selectedId) {
        books = newBooks;
        genres = allGenres;
        selected = selectedId;
        rebuild();
    }

    static double thickness(int pages) {
        return Math.max(30, Math.min(84, 24 + pages / 18.0));
    }

    private void rebuild() {
        laidOutWidth = getWidth();
        getChildren().clear();
        double available = laidOutWidth - getInsets().getLeft() - getInsets().getRight() - 24;
        if (available < 100) {
            return;
        }
        HBox row = null;
        double used = 0;
        for (Book book : books) {
            double width = thickness(book.pages());
            if (row == null || used + width + 3 > available) {
                row = new HBox(3);
                row.setAlignment(Pos.BOTTOM_LEFT);
                row.setMinHeight(SHELF_HEIGHT);
                row.getStyleClass().add("shelf-row");
                Region plank = new Region();
                plank.getStyleClass().add("plank");
                getChildren().add(new VBox(row, plank));
                used = 0;
            }
            row.getChildren().add(spine(book, width));
            used += width + 3;
        }
    }

    private Node spine(Book book, double width) {
        double height = 150 + Math.floorMod(book.title().hashCode(), 5) * 9;
        int index = Math.max(0, genres.indexOf(book.genre())) % COLORS.length;
        Label title = new Label(book.title());
        title.getStyleClass().add("spine-title");
        title.setStyle("-fx-text-fill: " + COLORS[index][1] + ";");
        title.setPrefSize(height - 20, width);
        title.setMinSize(height - 20, width);
        title.setMaxSize(height - 20, width);
        title.setAlignment(Pos.CENTER_LEFT);
        title.setWrapText(width > 40);
        title.setRotate(-90);
        // The label is rotated around its centre, so it is centred on the spine.
        title.setLayoutX((width - (height - 20)) / 2);
        title.setLayoutY((height - width) / 2);
        Pane face = new Pane(title);
        face.setMinSize(width, height);
        face.setPrefSize(width, height);

        Button button = new Button();
        button.setGraphic(face);
        button.setId("book-" + book.id());
        button.getStyleClass().add("spine");
        if (book.id() == selected) {
            button.getStyleClass().add("chosen");
            button.setTranslateY(-12);
        }
        button.setStyle("-fx-background-color: " + COLORS[index][0] + ";");
        button.setMinSize(width, height);
        button.setMaxSize(width, height);
        button.setAccessibleText(book.title() + " by " + book.author());
        button.setTooltip(new Tooltip(book.title() + "\n" + book.author() + "\n" + book.genre() + ", "
                + book.pages() + " pages"));
        button.setOnAction(e -> onSelect.accept(book));
        button.setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ENTER) {
                onSelect.accept(book);
                e.consume();
            }
        });
        return button;
    }
}
