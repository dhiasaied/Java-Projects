package com.devdhia.markdowneditor;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.stream.Collectors;
import javafx.animation.PauseTransition;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonBar;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.MenuButton;
import javafx.scene.control.MenuItem;
import javafx.scene.control.ScrollPane;
import javafx.scene.control.SplitPane;
import javafx.scene.control.TextArea;
import javafx.scene.image.Image;
import javafx.scene.input.KeyCode;
import javafx.scene.input.KeyCodeCombination;
import javafx.scene.input.KeyCombination;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.util.Duration;

/** Editor window: files, formatting shortcuts, outline and live preview. */
public class MarkdownEditorApp extends Application {

    private final TextArea source = new TextArea();
    private final VBox preview = new VBox(14);
    private final MenuButton outline = new MenuButton("Outline");
    private final Label counts = new Label();
    private final Label status = new Label();
    private final PreviewRenderer renderer = new PreviewRenderer(this::openLink);
    private final PauseTransition delay = new PauseTransition(Duration.millis(120));
    private List<Block> blocks = List.of();
    private String savedText = "";
    private Path file;
    private Stage stage;

    @Override
    public void start(Stage primaryStage) throws IOException {
        stage = primaryStage;
        try (var stream = getClass().getResourceAsStream("welcome.md")) {
            source.setText(new String(stream.readAllBytes(), StandardCharsets.UTF_8).replace("\r\n", "\n"));
        }
        savedText = source.getText();
        source.setId("source");
        source.setWrapText(true);
        source.textProperty().addListener((o, a, b) -> {
            updateTitle();
            delay.playFromStart();
        });
        delay.setOnFinished(e -> refresh());

        preview.setId("preview");
        preview.getStyleClass().add("preview");
        ScrollPane scroll = new ScrollPane(preview);
        scroll.getStyleClass().add("preview-scroll");
        scroll.setFitToWidth(true);
        scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
        SplitPane split = new SplitPane(source, scroll);
        split.setDividerPositions(0.48);

        BorderPane root = new BorderPane(split);
        root.getStyleClass().add("app");
        root.setTop(buildToolbar());
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        counts.setId("counts");
        HBox footer = new HBox(counts, spacer, status);
        footer.getStyleClass().add("footer");
        root.setBottom(footer);

        Scene scene = new Scene(root, 1140, 740);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        shortcut(scene, KeyCode.O, this::open);
        shortcut(scene, KeyCode.S, this::save);
        shortcut(scene, KeyCode.N, this::newDocument);
        shortcut(scene, KeyCode.B, () -> wrap("**"));
        shortcut(scene, KeyCode.I, () -> wrap("*"));
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setMinWidth(820);
        stage.setMinHeight(500);
        stage.setScene(scene);
        stage.setOnCloseRequest(e -> {
            if (!confirmDiscard()) {
                e.consume();
            }
        });
        updateTitle();
        refresh();
        stage.show();
    }

    private HBox buildToolbar() {
        Region spacer = new Region();
        HBox.setHgrow(spacer, Priority.ALWAYS);
        outline.setId("outline");
        HBox bar = new HBox(4, button("New", this::newDocument), button("Open", this::open),
                button("Save", this::save), button("Export HTML", this::exportHtml), spacer,
                button("Bold", () -> wrap("**")), button("Italic", () -> wrap("*")), button("Code", () -> wrap("`")),
                button("Heading", () -> prefix("## ")), button("List", () -> prefix("- ")),
                button("Task", () -> prefix("- [ ] ")), button("Quote", () -> prefix("> ")), outline);
        bar.setAlignment(Pos.CENTER_LEFT);
        bar.getStyleClass().add("toolbar");
        return bar;
    }

    private static Button button(String text, Runnable action) {
        Button button = new Button(text);
        button.setId("do-" + text.toLowerCase(Locale.ROOT).replace(' ', '-'));
        button.setMinWidth(Region.USE_PREF_SIZE);
        button.setOnAction(e -> action.run());
        return button;
    }

    private static void shortcut(Scene scene, KeyCode key, Runnable action) {
        scene.getAccelerators().put(new KeyCodeCombination(key, KeyCombination.SHORTCUT_DOWN), action);
    }

    private void refresh() {
        blocks = MarkdownParser.parse(source.getText());
        renderer.render(blocks, preview);
        outline.getItems().clear();
        for (Block block : blocks) {
            if (block instanceof Block.Heading heading) {
                String title = heading.spans().stream().map(Span::text).collect(Collectors.joining());
                MenuItem item = new MenuItem("    ".repeat(heading.level() - 1) + title);
                item.setMnemonicParsing(false);
                item.setOnAction(e -> goToLine(heading.line()));
                outline.getItems().add(item);
            }
        }
        outline.setDisable(outline.getItems().isEmpty());
        String text = source.getText().strip();
        int words = text.isEmpty() ? 0 : text.split("\\s+").length;
        int minutes = Math.max(1, Math.round(words / 220f));
        counts.setText(words + (words == 1 ? " word, " : " words, ") + source.getLength() + " characters, about "
                + minutes + " min to read");
    }

    private void goToLine(int line) {
        String[] lines = source.getText().split("\n", -1);
        int position = 0;
        for (int i = 0; i < Math.min(line, lines.length); i++) {
            position += lines[i].length() + 1;
        }
        source.requestFocus();
        // Moving to the end first makes the heading appear near the top of the editor.
        source.end();
        source.selectRange(position, Math.min(source.getLength(), position + lines[line].length()));
    }

    /** Surrounds the selection with a marker, or removes the marker when it is already there. */
    private void wrap(String marker) {
        int start = source.getSelection().getStart();
        int end = source.getSelection().getEnd();
        String text = source.getText();
        int size = marker.length();
        if (start >= size && end + size <= text.length() && text.startsWith(marker, start - size)
                && text.startsWith(marker, end)) {
            source.replaceText(start - size, end + size, text.substring(start, end));
            source.selectRange(start - size, end - size);
        } else {
            source.replaceText(start, end, marker + text.substring(start, end) + marker);
            source.selectRange(start + size, end + size);
        }
        source.requestFocus();
    }

    /** Adds a prefix to every selected line. */
    private void prefix(String prefix) {
        String text = source.getText();
        int start = text.lastIndexOf('\n', source.getSelection().getStart() - 1) + 1;
        int end = Math.max(start, source.getSelection().getEnd());
        String changed = prefix + text.substring(start, end).replace("\n", "\n" + prefix);
        source.replaceText(start, end, changed);
        source.positionCaret(start + changed.length());
        source.requestFocus();
    }

    private void newDocument() {
        if (confirmDiscard()) {
            load(null, "");
        }
    }

    private void open() {
        if (!confirmDiscard()) {
            return;
        }
        FileChooser chooser = chooser("Markdown", "*.md", "*.markdown", "*.txt");
        java.io.File chosen = chooser.showOpenDialog(stage);
        if (chosen == null) {
            return;
        }
        try {
            load(chosen.toPath(), Files.readString(chosen.toPath()).replace("\r\n", "\n"));
            status.setText("Opened " + chosen.getName() + ".");
        } catch (IOException ex) {
            status.setText("This file could not be read as UTF-8 text.");
        }
    }

    private void load(Path path, String text) {
        file = path;
        savedText = text;
        source.setText(text);
        updateTitle();
        refresh();
    }

    private boolean save() {
        if (file == null) {
            FileChooser chooser = chooser("Markdown", "*.md");
            chooser.setInitialFileName("document.md");
            java.io.File chosen = chooser.showSaveDialog(stage);
            if (chosen == null) {
                return false;
            }
            file = chosen.toPath();
        }
        if (!write(file, source.getText())) {
            return false;
        }
        savedText = source.getText();
        updateTitle();
        return true;
    }

    private void exportHtml() {
        FileChooser chooser = chooser("HTML page", "*.html");
        String name = file == null ? "document" : file.getFileName().toString().replaceFirst("\\.[^.]+$", "");
        chooser.setInitialFileName(name + ".html");
        java.io.File chosen = chooser.showSaveDialog(stage);
        if (chosen != null) {
            write(chosen.toPath(), HtmlExporter.page(name, MarkdownParser.parse(source.getText())));
        }
    }

    private boolean write(Path path, String text) {
        try {
            Files.writeString(path, text);
            status.setText("Saved " + path.getFileName() + ".");
            return true;
        } catch (IOException ex) {
            status.setText("The file could not be saved. Choose another folder and try again.");
            return false;
        }
    }

    private static FileChooser chooser(String label, String... extensions) {
        FileChooser chooser = new FileChooser();
        chooser.getExtensionFilters().add(new FileChooser.ExtensionFilter(label, extensions));
        return chooser;
    }

    private boolean isModified() {
        return !savedText.equals(source.getText());
    }

    private boolean confirmDiscard() {
        if (!isModified()) {
            return true;
        }
        ButtonType saveFirst = new ButtonType("Save", ButtonBar.ButtonData.YES);
        ButtonType discard = new ButtonType("Discard changes", ButtonBar.ButtonData.NO);
        Alert alert = new Alert(Alert.AlertType.NONE, "This document has unsaved changes.", saveFirst, discard,
                ButtonType.CANCEL);
        alert.initOwner(stage);
        alert.setTitle("Unsaved changes");
        Optional<ButtonType> answer = alert.showAndWait();
        return answer.isPresent() && (answer.get() == discard || answer.get() == saveFirst && save());
    }

    private void updateTitle() {
        String name = file == null ? "Untitled" : file.getFileName().toString();
        stage.setTitle((isModified() ? "* " : "") + name + " | Markdown Editor");
    }

    private void openLink(String link) {
        String lower = link.toLowerCase(Locale.ROOT);
        if (lower.startsWith("https://") || lower.startsWith("http://")) {
            getHostServices().showDocument(link);
        } else {
            status.setText("Only web links can be opened: " + link);
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
