package com.devdhia.kanbanboard;

import java.io.IOException;
import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.EnumMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import javafx.application.Application;
import javafx.application.Platform;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.TextField;
import javafx.scene.image.Image;
import javafx.scene.input.ClipboardContent;
import javafx.scene.input.Dragboard;
import javafx.scene.input.KeyCode;
import javafx.scene.input.MouseButton;
import javafx.scene.input.TransferMode;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.scene.paint.Color;
import javafx.stage.Stage;

/** Draws the board and handles drag and drop, keyboard moves and filtering. */
public class KanbanBoardApp extends Application {

    private static final DateTimeFormatter DAY = DateTimeFormatter.ofPattern("d MMM", Locale.ENGLISH);

    private final BoardFile file = BoardFile.standard();
    private final Map<Column, VBox> lists = new EnumMap<>(Column.class);
    private final Map<Column, Label> counters = new EnumMap<>(Column.class);
    private final TextField filter = new TextField();
    private final Label status = new Label();
    private final Region dropMarker = new Region();
    private Board board = new Board(List.of());
    private TaskEditor editor;
    private boolean readOnly;

    @Override
    public void start(Stage stage) {
        try {
            board = new Board(file.load());
        } catch (IOException ex) {
            // Saving is disabled so that a damaged file is never overwritten.
            readOnly = true;
            status.setText("The saved board could not be read. Changes will not be saved. File: " + file.path());
        }
        editor = new TaskEditor(task -> change(() -> board.save(task)), id -> change(() -> board.remove(id)));
        dropMarker.getStyleClass().add("drop-marker");

        HBox columns = new HBox(14);
        columns.getStyleClass().add("columns");
        for (Column column : Column.values()) {
            VBox view = buildColumn(column);
            HBox.setHgrow(view, Priority.ALWAYS);
            columns.getChildren().add(view);
        }
        BorderPane main = new BorderPane(columns);
        main.setTop(buildHeader());
        status.getStyleClass().add("status");
        status.setWrapText(true);
        main.setBottom(status);
        StackPane root = new StackPane(main, editor);
        root.getStyleClass().add("app");

        Scene scene = new Scene(root, 1120, 700);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Kanban Board");
        stage.setMinWidth(860);
        stage.setMinHeight(560);
        stage.setScene(scene);
        render();
        stage.show();
    }

    private HBox buildHeader() {
        Label title = new Label("Kanban Board");
        title.getStyleClass().add("app-title");
        filter.setId("filter");
        filter.setPromptText("Filter by title, details or tag");
        filter.setPrefColumnCount(22);
        filter.textProperty().addListener((o, a, b) -> render());
        Button add = new Button("New task");
        add.setId("new-task");
        add.getStyleClass().add("primary");
        add.setOnAction(e -> editor.create(Column.TODO));
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox header = new HBox(12, title, spacer, filter, add);
        header.setAlignment(Pos.CENTER_LEFT);
        header.getStyleClass().add("header");
        return header;
    }

    private VBox buildColumn(Column column) {
        Label name = new Label(column.label());
        name.getStyleClass().add("column-title");
        Label counter = new Label();
        counter.setId("count-" + column.name().toLowerCase(Locale.ROOT));
        counters.put(column, counter);
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox head = new HBox(name, spacer, counter);
        head.setAlignment(Pos.CENTER_LEFT);

        VBox list = new VBox(10);
        list.getStyleClass().add("card-list");
        lists.put(column, list);
        ScrollPane scroll = new ScrollPane(list);
        scroll.setFitToWidth(true);
        scroll.setFitToHeight(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        VBox.setVgrow(scroll, Priority.ALWAYS);

        list.setOnDragOver(e -> {
            if (e.getDragboard().hasString()) {
                e.acceptTransferModes(TransferMode.MOVE);
                list.getChildren().remove(dropMarker);
                list.getChildren().add(insertIndex(list, e.getY()), dropMarker);
            }
            e.consume();
        });
        list.setOnDragExited(e -> list.getChildren().remove(dropMarker));
        list.setOnDragDropped(e -> {
            list.getChildren().remove(dropMarker);
            int index = insertIndex(list, e.getY());
            String before = index < list.getChildren().size() ? (String) list.getChildren().get(index).getUserData()
                    : null;
            String id = e.getDragboard().getString();
            e.setDropCompleted(true);
            e.consume();
            Platform.runLater(() -> change(() -> board.move(id, column, before)));
        });

        VBox view = new VBox(10, head, scroll);
        view.getStyleClass().add("column");
        view.setPrefWidth(250);
        view.setMinWidth(0);
        return view;
    }

    private static int insertIndex(VBox list, double y) {
        int index = 0;
        for (Node card : list.getChildren()) {
            if (y < card.getBoundsInParent().getCenterY()) {
                return index;
            }
            index++;
        }
        return index;
    }

    private void render() {
        LocalDate today = LocalDate.now();
        lists.forEach((column, list) -> {
            List<Task> tasks = board.in(column);
            list.getChildren().clear();
            tasks.stream().filter(task -> task.matches(filter.getText()))
                    .forEach(task -> list.getChildren().add(buildCard(task, today)));
            if (list.getChildren().isEmpty()) {
                Label empty = new Label(tasks.isEmpty() ? emptyText(column) : "No task matches the filter.");
                empty.getStyleClass().add("empty");
                empty.setWrapText(true);
                list.getChildren().add(empty);
            }
            Label counter = counters.get(column);
            counter.setText(tasks.size() + (column.limit() > 0 ? " of " + column.limit() + " max" : ""));
            counter.getStyleClass().setAll("label", "counter");
            if (board.isOverLimit(column)) {
                counter.getStyleClass().add("over");
            }
        });
    }

    private static String emptyText(Column column) {
        return column == Column.TODO ? "Select New task to add your first card." : "Drop a card here.";
    }

    private VBox buildCard(Task task, LocalDate today) {
        Label title = new Label(task.title());
        title.getStyleClass().add("card-title");
        title.setMinHeight(Region.USE_PREF_SIZE);
        title.setWrapText(true);
        VBox card = new VBox(7, title);
        card.setId("card-" + task.id());
        card.setUserData(task.id());
        card.getStyleClass().add("card");
        if (task.column() == Column.DONE) {
            card.getStyleClass().add("done");
        }
        if (!task.details().isEmpty()) {
            Label details = new Label(task.details().lines().findFirst().orElse(""));
            details.getStyleClass().add("card-details");
            card.getChildren().add(details);
        }
        FlowPane facts = new FlowPane(8, 4);
        if (!task.tag().isEmpty()) {
            facts.getChildren().add(fact(task.tag(), "tag"));
        }
        if (task.priority() == com.devdhia.kanbanboard.Priority.HIGH) {
            facts.getChildren().add(fact("High priority", "high"));
        }
        if (task.due() != null) {
            boolean late = task.isOverdue(today);
            facts.getChildren().add(fact((late ? "Overdue, " : "Due ") + DAY.format(task.due()), late ? "late" : "due"));
        }
        if (!facts.getChildren().isEmpty()) {
            card.getChildren().add(facts);
        }

        card.setFocusTraversable(true);
        card.setAccessibleText(task.title() + ", " + task.column().label()
                + ". Press Enter to edit, Control with an arrow to move.");
        card.setOnMouseClicked(e -> {
            if (e.getButton() == MouseButton.PRIMARY && e.isStillSincePress()) {
                editor.edit(task);
            }
        });
        card.setOnKeyPressed(e -> {
            int step = e.getCode() == KeyCode.LEFT ? -1 : e.getCode() == KeyCode.RIGHT ? 1 : 0;
            int target = task.column().ordinal() + step;
            if (e.getCode() == KeyCode.ENTER) {
                editor.edit(task);
                e.consume();
            } else if (step != 0 && e.isShortcutDown() && target >= 0 && target < Column.values().length) {
                change(() -> board.move(task.id(), Column.values()[target], null));
                Node moved = card.getScene() == null ? editor.getScene().lookup("#card-" + task.id()) : card;
                if (moved != null) {
                    moved.requestFocus();
                }
                e.consume();
            }
        });
        card.setOnDragDetected(e -> {
            Dragboard dragboard = card.startDragAndDrop(TransferMode.MOVE);
            SnapshotParameters parameters = new SnapshotParameters();
            parameters.setFill(Color.TRANSPARENT);
            dragboard.setDragView(card.snapshot(parameters, null), e.getX(), e.getY());
            ClipboardContent content = new ClipboardContent();
            content.putString(task.id());
            dragboard.setContent(content);
            card.setOpacity(0.4);
            e.consume();
        });
        card.setOnDragDone(e -> card.setOpacity(1));
        return card;
    }

    private static Label fact(String text, String style) {
        Label label = new Label(text);
        label.getStyleClass().addAll("fact", style);
        return label;
    }

    private void change(Runnable action) {
        action.run();
        render();
        if (readOnly) {
            return;
        }
        try {
            file.save(board.tasks());
            status.setText("");
        } catch (IOException ex) {
            status.setText("The board could not be saved. Check the access rights of " + file.path().getParent());
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
