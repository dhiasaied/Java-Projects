package com.devdhia.kanbanboard;

import java.util.UUID;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Label;
import javafx.scene.control.TextArea;
import javafx.scene.control.TextField;
import javafx.scene.input.KeyCode;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;

/** Form displayed above the board to create, edit or delete a task. */
public class TaskEditor extends StackPane {

    private final Label heading = new Label();
    private final TextField title = new TextField();
    private final TextArea details = new TextArea();
    private final TextField tag = new TextField();
    private final ComboBox<com.devdhia.kanbanboard.Priority> priority = new ComboBox<>();
    private final ComboBox<Column> column = new ComboBox<>();
    private final DatePicker due = new DatePicker();
    private final Label error = new Label("Give the task a title.");
    private final Button delete = new Button("Delete");
    private String id;

    public TaskEditor(Consumer<Task> onSave, Consumer<String> onDelete) {
        getStyleClass().add("overlay");
        setVisible(false);
        heading.getStyleClass().add("editor-heading");
        title.setId("task-title");
        details.setId("task-details");
        details.setPrefRowCount(4);
        details.setWrapText(true);
        tag.setId("task-tag");
        priority.getItems().addAll(com.devdhia.kanbanboard.Priority.values());
        column.getItems().addAll(Column.values());
        due.setMaxWidth(Double.MAX_VALUE);
        error.getStyleClass().add("error");

        Button save = new Button("Save task");
        save.setId("task-save");
        save.getStyleClass().add("primary");
        save.setOnAction(e -> {
            if (title.getText().isBlank()) {
                error.setVisible(true);
                title.requestFocus();
                return;
            }
            onSave.accept(new Task(id, title.getText(), details.getText(), tag.getText(), priority.getValue(),
                    due.getValue(), column.getValue()));
            setVisible(false);
        });
        title.setOnAction(e -> save.fire());
        Button cancel = new Button("Cancel");
        cancel.setId("task-cancel");
        cancel.setOnAction(e -> setVisible(false));
        delete.setOnAction(e -> {
            onDelete.accept(id);
            setVisible(false);
        });
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        HBox actions = new HBox(10, save, cancel, spacer, delete);

        HBox first = new HBox(14, field("Column", column), field("Priority", priority));
        HBox second = new HBox(14, field("Tag", tag), field("Due date", due));
        VBox form = new VBox(14, heading, field("Title", title), error, field("Details", details), first, second,
                actions);
        form.getStyleClass().add("editor");
        form.setMaxSize(480, Region.USE_PREF_SIZE);
        error.managedProperty().bind(error.visibleProperty());
        StackPane.setAlignment(form, Pos.CENTER);
        getChildren().add(form);
        setOnKeyPressed(e -> {
            if (e.getCode() == KeyCode.ESCAPE) {
                setVisible(false);
                e.consume();
            }
        });
    }

    public void create(Column target) {
        open("New task", new Task(UUID.randomUUID().toString(), "-", "", "",
                com.devdhia.kanbanboard.Priority.NORMAL, null, target));
        title.clear();
        delete.setVisible(false);
    }

    public void edit(Task task) {
        open("Edit task", task);
        delete.setVisible(true);
    }

    private void open(String text, Task task) {
        id = task.id();
        heading.setText(text);
        title.setText(task.title());
        details.setText(task.details());
        tag.setText(task.tag());
        priority.setValue(task.priority());
        column.setValue(task.column());
        due.setValue(task.due());
        error.setVisible(false);
        setVisible(true);
        title.requestFocus();
        title.end();
    }

    private static VBox field(String text, javafx.scene.control.Control control) {
        Label label = new Label(text);
        label.setLabelFor(control);
        control.setMaxWidth(Double.MAX_VALUE);
        VBox box = new VBox(5, label, control);
        HBox.setHgrow(box, Priority.ALWAYS);
        box.setPrefWidth(200);
        return box;
    }
}
