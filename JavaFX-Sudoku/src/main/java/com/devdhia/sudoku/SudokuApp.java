package com.devdhia.sudoku;

import java.util.Random;
import javafx.animation.KeyFrame;
import javafx.animation.PauseTransition;
import javafx.animation.Timeline;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyEvent;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.RowConstraints;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Draws the grid and translates mouse and keyboard input into moves. */
public class SudokuApp extends Application {

    private final Random random = new Random();
    private final StackPane[] cells = new StackPane[81];
    private final Label[] digits = new Label[81];
    private final GridPane[] notes = new GridPane[81];
    private final Button[] keys = new Button[10];
    private final Label time = new Label();
    private final Label message = new Label();
    private final Label level = new Label();
    private final ToggleButton noteMode = new ToggleButton("Notes");
    private Game game;
    private int selected = 40;
    private int seconds;

    @Override
    public void start(Stage stage) {
        HBox root = new HBox(36, buildBoard(), buildPanel());
        root.setAlignment(Pos.CENTER);
        root.getStyleClass().add("app");

        Scene scene = new Scene(root, 960, 680);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        scene.addEventFilter(KeyEvent.KEY_PRESSED, this::handleKey);
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Sudoku");
        stage.setMinWidth(780);
        stage.setMinHeight(600);
        stage.setScene(scene);
        newGame(Difficulty.EASY);
        stage.show();

        Timeline clock = new Timeline(new KeyFrame(Duration.seconds(1), e -> {
            if (!game.isSolved() && !stage.isIconified()) {
                seconds++;
                updateTime();
            }
        }));
        clock.setCycleCount(Timeline.INDEFINITE);
        clock.play();
    }

    private Region buildBoard() {
        GridPane grid = new GridPane();
        grid.getStyleClass().add("board");
        for (int i = 0; i < 9; i++) {
            ColumnConstraints column = new ColumnConstraints();
            column.setPercentWidth(100.0 / 9);
            grid.getColumnConstraints().add(column);
            RowConstraints row = new RowConstraints();
            row.setPercentHeight(100.0 / 9);
            grid.getRowConstraints().add(row);
        }
        for (int i = 0; i < 81; i++) {
            int cell = i;
            digits[i] = new Label();
            notes[i] = new GridPane();
            notes[i].setAlignment(Pos.CENTER);
            notes[i].getStyleClass().add("notes");
            for (int digit = 1; digit <= 9; digit++) {
                Label note = new Label();
                note.getStyleClass().add("note");
                notes[i].add(note, (digit - 1) % 3, (digit - 1) / 3);
            }
            cells[i] = new StackPane(notes[i], digits[i]);
            cells[i].setId("cell-" + i);
            cells[i].setMinSize(0, 0);
            cells[i].setPrefSize(64, 64);
            cells[i].setOnMousePressed(e -> {
                selected = cell;
                render();
            });
            grid.add(cells[i], i % 9, i / 9);
        }
        // Keeps the board square inside the available space.
        StackPane holder = new StackPane(grid);
        holder.setMinSize(360, 360);
        holder.setPrefSize(600, 600);
        HBox.setHgrow(holder, Priority.ALWAYS);
        grid.maxWidthProperty().bind(javafx.beans.binding.Bindings.min(holder.widthProperty(), holder.heightProperty()));
        grid.maxHeightProperty().bind(grid.maxWidthProperty());
        return holder;
    }

    private VBox buildPanel() {
        Label title = new Label("Sudoku");
        title.getStyleClass().add("app-title");
        level.getStyleClass().add("muted");
        time.setId("time");
        time.getStyleClass().add("time");

        GridPane pad = new GridPane();
        pad.setHgap(6);
        pad.setVgap(6);
        for (int digit = 1; digit <= 9; digit++) {
            int value = digit;
            keys[digit] = new Button(String.valueOf(digit));
            keys[digit].setId("key-" + digit);
            keys[digit].getStyleClass().add("key");
            keys[digit].setFocusTraversable(false);
            keys[digit].setOnAction(e -> input(value));
            pad.add(keys[digit], (digit - 1) % 3, (digit - 1) / 3);
        }

        noteMode.setId("notes");
        noteMode.setFocusTraversable(false);
        Button erase = action("Erase", "erase", () -> game.erase(selected));
        Button undo = action("Undo", "undo", () -> game.undo());
        Button hint = action("Hint", "hint", () -> game.hint(selected));
        GridPane tools = new GridPane();
        tools.setHgap(6);
        tools.setVgap(6);
        noteMode.setPrefWidth(105);
        tools.addRow(0, noteMode, erase);
        tools.addRow(1, undo, hint);

        Label newLabel = new Label("New puzzle");
        newLabel.getStyleClass().add("section");
        HBox levels = new HBox(6);
        for (Difficulty difficulty : Difficulty.values()) {
            Button button = new Button(difficulty.toString());
            button.setId("new-" + difficulty.name().toLowerCase());
            button.setFocusTraversable(false);
            button.setMinWidth(Region.USE_PREF_SIZE);
            button.setOnAction(e -> newGame(difficulty));
            levels.getChildren().add(button);
        }
        message.setId("message");
        message.getStyleClass().add("message");
        message.setWrapText(true);
        message.setMinHeight(62);
        message.setAlignment(Pos.TOP_LEFT);

        VBox panel = new VBox(14, new VBox(-2, title, level), time, pad, tools, newLabel, levels, message);
        panel.setAlignment(Pos.CENTER_LEFT);
        panel.setMinWidth(222);
        panel.setPrefWidth(222);
        return panel;
    }

    private Button action(String text, String id, Runnable action) {
        Button button = new Button(text);
        button.setId(id);
        button.setFocusTraversable(false);
        button.setPrefWidth(105);
        button.setOnAction(e -> {
            if (!game.isSolved()) {
                action.run();
                render();
            }
        });
        return button;
    }

    private void newGame(Difficulty difficulty) {
        game = new Game(Puzzle.generate(difficulty, random));
        seconds = 0;
        level.setText(difficulty + " puzzle");
        message.setText("Use the arrow keys and 1 to 9. Press N for notes.");
        for (StackPane cell : cells) {
            cell.setScaleX(1);
            cell.setScaleY(1);
        }
        updateTime();
        render();
    }

    private void handleKey(KeyEvent e) {
        KeyCode code = e.getCode();
        int row = selected / 9;
        int column = selected % 9;
        switch (code) {
            case UP -> selected = (row + 8) % 9 * 9 + column;
            case DOWN -> selected = (row + 1) % 9 * 9 + column;
            case LEFT -> selected = row * 9 + (column + 8) % 9;
            case RIGHT -> selected = row * 9 + (column + 1) % 9;
            case BACK_SPACE, DELETE, DIGIT0, NUMPAD0 -> {
                if (!game.isSolved()) {
                    game.erase(selected);
                }
            }
            case N -> noteMode.setSelected(!noteMode.isSelected());
            case Z -> {
                if (e.isShortcutDown() && !game.isSolved()) {
                    game.undo();
                }
            }
            default -> {
                int digit = digitOf(code);
                if (digit == 0) {
                    return;
                }
                input(digit);
            }
        }
        e.consume();
        render();
    }

    private static int digitOf(KeyCode code) {
        String name = code.name();
        if (name.matches("(DIGIT|NUMPAD)[1-9]")) {
            return name.charAt(name.length() - 1) - '0';
        }
        return 0;
    }

    private void input(int digit) {
        if (game.isSolved()) {
            return;
        }
        if (noteMode.isSelected()) {
            game.toggleNote(selected, digit);
        } else {
            game.enter(selected, digit);
        }
        render();
        if (game.isSolved()) {
            celebrate();
        }
    }

    private void render() {
        int chosen = game.value(selected);
        boolean conflict = false;
        for (int i = 0; i < 81; i++) {
            int value = game.value(i);
            digits[i].setText(value == 0 ? "" : String.valueOf(value));
            notes[i].setVisible(value == 0);
            for (int digit = 1; digit <= 9; digit++) {
                ((Label) notes[i].getChildren().get(digit - 1)).setText(game.hasNote(i, digit) ? "" + digit : "");
            }
            var classes = cells[i].getStyleClass();
            classes.setAll("cell");
            if (i % 9 == 2 || i % 9 == 5) {
                classes.add(i / 9 == 2 || i / 9 == 5 ? "edge-both" : "edge-right");
            } else if (i / 9 == 2 || i / 9 == 5) {
                classes.add("edge-bottom");
            }
            if (game.isClue(i)) {
                classes.add("clue");
            }
            if (i == selected) {
                classes.add("selected");
            } else if (chosen != 0 && value == chosen) {
                classes.add("same");
            } else if (Game.related(i, selected)) {
                classes.add("related");
            }
            if (game.isConflict(i)) {
                classes.add("conflict");
                conflict = true;
            }
        }
        for (int digit = 1; digit <= 9; digit++) {
            keys[digit].setDisable(game.remaining(digit) == 0);
        }
        if (game.isSolved()) {
            message.setText("Solved in " + time.getText()
                    + (game.hints() == 0 ? " without a hint." : " with " + game.hints()
                    + (game.hints() == 1 ? " hint." : " hints.")));
        } else if (conflict) {
            message.setText("A digit is repeated in a row, column or box.");
        } else if (message.getText().startsWith("A digit")) {
            message.setText("");
        }
    }

    /** A wave that crosses the board from the last cell played. */
    private void celebrate() {
        for (int i = 0; i < 81; i++) {
            StackPane cell = cells[i];
            int distance = Math.abs(i / 9 - selected / 9) + Math.abs(i % 9 - selected % 9);
            PauseTransition wait = new PauseTransition(Duration.millis(distance * 45.0));
            wait.setOnFinished(e -> {
                if (!cell.getStyleClass().contains("won")) {
                    cell.getStyleClass().add("won");
                }
            });
            wait.play();
        }
    }

    private void updateTime() {
        time.setText(String.format("%02d:%02d", seconds / 60, seconds % 60));
    }

    public static void main(String[] args) {
        launch(args);
    }
}
