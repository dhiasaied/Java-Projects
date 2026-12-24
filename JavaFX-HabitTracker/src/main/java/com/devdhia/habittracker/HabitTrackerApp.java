package com.devdhia.habittracker;

import java.io.IOException;
import java.time.LocalDate;
import java.time.YearMonth;
import java.time.format.DateTimeFormatter;
import java.time.format.TextStyle;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import javafx.application.Application;
import javafx.geometry.HPos;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.Button;
import javafx.scene.control.ContextMenu;
import javafx.scene.control.Label;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.control.TextInputDialog;
import javafx.scene.control.ToggleButton;
import javafx.scene.image.Image;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.Stage;

/** Month grid with one row per habit. Consecutive days join into a single bar. */
public class HabitTrackerApp extends Application {

    private static final DateTimeFormatter MONTH = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH);
    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMMM yyyy", Locale.ENGLISH);

    private final HabitFile file = HabitFile.standard();
    private final GridPane grid = new GridPane();
    private final Label monthLabel = new Label();
    private final Label summary = new Label();
    private final Label status = new Label();
    private final TextField newHabit = new TextField();
    private final Button next = new Button("Next");
    private List<Habit> habits = new ArrayList<>();
    private YearMonth month = YearMonth.now();
    private boolean readOnly;
    private Stage stage;

    @Override
    public void start(Stage primaryStage) {
        stage = primaryStage;
        try {
            habits = file.load();
        } catch (IOException ex) {
            // Saving is disabled so that a damaged file is never overwritten.
            readOnly = true;
            status.setText("The saved habits could not be read. Changes will not be saved. File: " + file.path());
        }
        BorderPane root = new BorderPane();
        root.getStyleClass().add("app");
        root.setTop(buildHeader());
        grid.getStyleClass().add("grid");
        ScrollPane scroll = new ScrollPane(grid);
        scroll.setFitToWidth(true);
        root.setCenter(scroll);
        root.setBottom(buildFooter());

        Scene scene = new Scene(root, 1160, 640);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Habit Tracker");
        stage.setMinWidth(980);
        stage.setMinHeight(460);
        stage.setScene(scene);
        render();
        stage.show();
    }

    private HBox buildHeader() {
        monthLabel.setId("month");
        monthLabel.getStyleClass().add("month");
        summary.setId("summary");
        summary.getStyleClass().add("summary");
        Button previous = new Button("Previous");
        previous.setId("previous");
        previous.setOnAction(e -> showMonth(month.minusMonths(1)));
        Button today = new Button("This month");
        today.setOnAction(e -> showMonth(YearMonth.now()));
        next.setId("next");
        next.setOnAction(e -> showMonth(month.plusMonths(1)));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(8, new VBox(monthLabel, summary), spacer, previous, today, next);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        return header;
    }

    private HBox buildFooter() {
        newHabit.setId("new-habit");
        newHabit.setPromptText("Name a new habit");
        newHabit.setPrefColumnCount(24);
        Button add = new Button("Add habit");
        add.setId("add-habit");
        add.getStyleClass().add("primary");
        add.setOnAction(e -> addHabit());
        newHabit.setOnAction(e -> addHabit());
        status.getStyleClass().add("status");
        status.setWrapText(true);
        HBox footer = new HBox(10, newHabit, add, status);
        footer.setAlignment(Pos.CENTER_LEFT);
        footer.getStyleClass().add("footer");
        return footer;
    }

    private void showMonth(YearMonth target) {
        month = target;
        render();
    }

    private void addHabit() {
        if (newHabit.getText().isBlank()) {
            status.setText("Type a name first, for example Read 20 minutes.");
            newHabit.requestFocus();
            return;
        }
        habits.add(new Habit(newHabit.getText(), List.of()));
        newHabit.clear();
        save();
        render();
    }

    private void render() {
        LocalDate today = LocalDate.now();
        monthLabel.setText(MONTH.format(month));
        next.setDisable(!month.isBefore(YearMonth.now()));
        grid.getChildren().clear();
        grid.getColumnConstraints().clear();
        grid.getColumnConstraints().add(new ColumnConstraints(170, 200, 260));
        int length = month.lengthOfMonth();
        for (int day = 1; day <= length; day++) {
            ColumnConstraints constraints = new ColumnConstraints(18, 26, 40);
            constraints.setHgrow(Priority.ALWAYS);
            constraints.setHalignment(HPos.CENTER);
            grid.getColumnConstraints().add(constraints);
            LocalDate date = month.atDay(day);
            String letter = date.getDayOfWeek().getDisplayName(TextStyle.NARROW, Locale.ENGLISH);
            Label head = new Label(letter + "\n" + day);
            head.getStyleClass().add("day-head");
            if (date.equals(today)) {
                head.getStyleClass().add("today");
            }
            grid.add(head, day, 0);
        }
        for (String title : new String[]{"Streak", "Best"}) {
            ColumnConstraints constraints = new ColumnConstraints(62);
            constraints.setHalignment(HPos.RIGHT);
            grid.getColumnConstraints().add(constraints);
            Label head = new Label(title);
            head.getStyleClass().add("day-head");
            grid.add(head, title.equals("Streak") ? length + 1 : length + 2, 0);
        }
        if (habits.isEmpty()) {
            Label empty = new Label("Nothing to track yet. Name your first habit below.");
            empty.getStyleClass().add("empty");
            grid.add(empty, 0, 1, length + 3, 1);
        }
        for (int row = 0; row < habits.size(); row++) {
            addRow(habits.get(row), row, today);
        }
        updateSummary(today);
    }

    private void addRow(Habit habit, int row, LocalDate today) {
        Button name = new Button(habit.name());
        name.setId("habit-" + row);
        name.getStyleClass().add("habit-name");
        name.setMaxWidth(Double.MAX_VALUE);
        name.setAlignment(Pos.CENTER_LEFT);
        MenuItem rename = new MenuItem("Rename");
        rename.setOnAction(e -> rename(habit));
        MenuItem delete = new MenuItem("Delete habit and its history");
        delete.setOnAction(e -> {
            habits.remove(habit);
            save();
            render();
        });
        ContextMenu menu = new ContextMenu(rename, delete);
        name.setOnAction(e -> menu.show(name, javafx.geometry.Side.BOTTOM, 0, 0));
        grid.add(name, 0, row + 1);

        for (int day = 1; day <= month.lengthOfMonth(); day++) {
            LocalDate date = month.atDay(day);
            ToggleButton cell = new ToggleButton();
            cell.setId("cell-" + row + "-" + day);
            cell.getStyleClass().add("cell");
            cell.setMaxWidth(Double.MAX_VALUE);
            cell.setSelected(habit.isDone(date));
            cell.setDisable(date.isAfter(today));
            cell.setAccessibleText(habit.name() + ", " + DAY.format(date));
            boolean left = day > 1 && habit.isDone(date.minusDays(1));
            boolean right = day < month.lengthOfMonth() && habit.isDone(date.plusDays(1));
            if (habit.isDone(date)) {
                cell.getStyleClass().add(left && right ? "middle" : left ? "end" : right ? "start" : "single");
            }
            String id = cell.getId();
            cell.setOnAction(e -> {
                habit.toggle(date);
                save();
                render();
                Node same = grid.lookup("#" + id);
                if (same != null) {
                    same.requestFocus();
                }
            });
            grid.add(cell, day, row + 1);
        }
        Label current = new Label(String.valueOf(habit.currentStreak(today)));
        current.setId("streak-" + row);
        current.getStyleClass().add("streak");
        Label best = new Label(String.valueOf(habit.bestStreak()));
        best.getStyleClass().add("best");
        grid.add(current, month.lengthOfMonth() + 1, row + 1);
        grid.add(best, month.lengthOfMonth() + 2, row + 1);
    }

    private void updateSummary(LocalDate today) {
        int elapsed = month.equals(YearMonth.from(today)) ? today.getDayOfMonth() : month.lengthOfMonth();
        int possible = elapsed * habits.size();
        int done = habits.stream().mapToInt(habit -> habit.countIn(month)).sum();
        summary.setText(possible == 0 ? "No habit yet"
                : done + " of " + possible + " possible check-ins (" + Math.round(100.0 * done / possible) + "%)");
    }

    private void rename(Habit habit) {
        TextInputDialog dialog = new TextInputDialog(habit.name());
        dialog.initOwner(stage);
        dialog.setTitle("Rename habit");
        dialog.setHeaderText(null);
        dialog.setGraphic(null);
        dialog.setContentText("New name");
        dialog.showAndWait().filter(name -> !name.isBlank()).ifPresent(name -> {
            habit.rename(name);
            save();
            render();
        });
    }

    private void save() {
        if (readOnly) {
            return;
        }
        try {
            file.save(habits);
            status.setText("");
        } catch (IOException ex) {
            status.setText("Habits could not be saved. Check the access rights of " + file.path().getParent());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
