package com.devdhia.booklibrary;

import java.sql.SQLException;
import java.util.List;
import javafx.fxml.FXML;
import javafx.scene.control.Button;
import javafx.scene.control.ComboBox;
import javafx.scene.control.Label;
import javafx.scene.control.TextField;
import javafx.scene.layout.VBox;

/** Controller of {@code library.fxml}. */
public class LibraryController {

    private static final String ANY_STATUS = "Any status";

    private final BookRepository repository;
    private Book current;
    private boolean deleteArmed;

    @FXML private TextField search;
    @FXML private ComboBox<Object> statusFilter;
    @FXML private ShelfView shelf;
    @FXML private VBox emptyBox;
    @FXML private Label emptyText;
    @FXML private Button samples;
    @FXML private Label summary;
    @FXML private Label formTitle;
    @FXML private TextField title;
    @FXML private TextField author;
    @FXML private ComboBox<String> genre;
    @FXML private TextField pages;
    @FXML private ComboBox<Status> status;
    @FXML private ComboBox<String> rating;
    @FXML private Button delete;
    @FXML private Label message;

    public LibraryController(BookRepository repository) {
        this.repository = repository;
    }

    @FXML
    private void initialize() {
        statusFilter.getItems().add(ANY_STATUS);
        statusFilter.getItems().addAll((Object[]) Status.values());
        statusFilter.setValue(ANY_STATUS);
        status.getItems().addAll(Status.values());
        rating.getItems().addAll("Not rated", "1 of 5", "2 of 5", "3 of 5", "4 of 5", "5 of 5");
        search.textProperty().addListener((o, a, b) -> refresh());
        statusFilter.valueProperty().addListener((o, a, b) -> refresh());
        shelf.setOnSelect(this::edit);
        newBook();
    }

    @FXML
    private void newBook() {
        current = null;
        formTitle.setText("New book");
        title.clear();
        author.clear();
        genre.getEditor().clear();
        genre.setValue(null);
        pages.clear();
        status.setValue(Status.TO_READ);
        rating.getSelectionModel().select(0);
        message.setText("");
        disarmDelete();
        refresh();
        title.requestFocus();
    }

    private void edit(Book book) {
        current = book;
        formTitle.setText("Edit book");
        title.setText(book.title());
        author.setText(book.author());
        genre.setValue(book.genre());
        genre.getEditor().setText(book.genre());
        pages.setText(String.valueOf(book.pages()));
        status.setValue(book.status());
        rating.getSelectionModel().select(book.rating());
        message.setText("");
        disarmDelete();
        refresh();
    }

    @FXML
    private void save() {
        title.getStyleClass().remove("invalid");
        pages.getStyleClass().remove("invalid");
        String count = pages.getText().strip();
        boolean validPages = count.matches("\\d{1,5}") && Integer.parseInt(count) >= 1
                && Integer.parseInt(count) <= 10_000;
        if (title.getText().isBlank() || !validPages) {
            if (title.getText().isBlank()) {
                title.getStyleClass().add("invalid");
            }
            if (!validPages) {
                pages.getStyleClass().add("invalid");
            }
            message.setText(title.getText().isBlank() ? "Enter a title." : "Enter a number of pages from 1 to 10,000.");
            return;
        }
        Book book = new Book(current == null ? 0 : current.id(), title.getText(), author.getText(),
                genre.getEditor().getText(), Integer.parseInt(count), status.getValue(),
                rating.getSelectionModel().getSelectedIndex());
        try {
            Book saved = repository.save(book);
            edit(saved);
            message.setText("Saved.");
        } catch (SQLException ex) {
            message.setText("The book could not be saved.");
        }
    }

    /** The first click asks for confirmation, the second one deletes. */
    @FXML
    private void delete() {
        if (!deleteArmed) {
            deleteArmed = true;
            delete.setText("Confirm deletion");
            return;
        }
        try {
            repository.delete(current.id());
            newBook();
            message.setText("Book deleted.");
        } catch (SQLException ex) {
            message.setText("The book could not be deleted.");
        }
    }

    @FXML
    private void addSamples() {
        try {
            for (Book book : SampleBooks.ALL) {
                repository.save(book);
            }
        } catch (SQLException ex) {
            message.setText("The examples could not be added.");
        }
        refresh();
    }

    private void disarmDelete() {
        deleteArmed = false;
        delete.setText("Delete");
        delete.setVisible(current != null);
    }

    private void refresh() {
        try {
            List<Book> all = repository.find("", null);
            List<String> genres = all.stream().map(Book::genre).distinct().toList();
            Object wanted = statusFilter.getValue();
            List<Book> found = repository.find(search.getText(), wanted instanceof Status s ? s : null);
            shelf.show(found, genres, current == null ? 0 : current.id());

            String typed = genre.getEditor().getText();
            genre.getItems().setAll(genres.stream().filter(name -> !name.isEmpty()).toList());
            genre.getEditor().setText(typed);

            emptyBox.setVisible(found.isEmpty());
            samples.setVisible(all.isEmpty());
            emptyText.setText(all.isEmpty() ? "Your shelf is empty. Add a book, or start with a few classics."
                    : "No book matches this search.");
            long finished = all.stream().filter(book -> book.status() == Status.FINISHED).count();
            int read = all.stream().filter(book -> book.status() == Status.FINISHED).mapToInt(Book::pages).sum();
            summary.setText(all.size() + (all.size() == 1 ? " book, " : " books, ") + finished + " finished, "
                    + String.format(java.util.Locale.ENGLISH, "%,d", read) + " pages read");
        } catch (SQLException ex) {
            message.setText("The library could not be read.");
        }
    }
}
