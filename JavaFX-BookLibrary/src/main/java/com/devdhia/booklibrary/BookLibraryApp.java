package com.devdhia.booklibrary;

import java.io.IOException;
import java.sql.SQLException;
import javafx.application.Application;
import javafx.fxml.FXMLLoader;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.image.Image;
import javafx.stage.Stage;

/** Opens the database and loads the main view. */
public class BookLibraryApp extends Application {

    private BookRepository repository;

    @Override
    public void start(Stage stage) throws IOException {
        try {
            repository = BookRepository.standard();
        } catch (SQLException | IOException ex) {
            new Alert(Alert.AlertType.ERROR, "The library database could not be opened.\n" + ex.getMessage())
                    .showAndWait();
            return;
        }
        FXMLLoader loader = new FXMLLoader(getClass().getResource("library.fxml"));
        loader.setController(new LibraryController(repository));
        Scene scene = new Scene(loader.load(), 1120, 740);
        scene.getStylesheets().add(getClass().getResource("styles.css").toExternalForm());
        stage.getIcons().add(new Image(getClass().getResourceAsStream("icon.png")));
        stage.setTitle("Book Library");
        stage.setMinWidth(820);
        stage.setMinHeight(620);
        stage.setScene(scene);
        stage.show();
    }

    @Override
    public void stop() throws SQLException {
        if (repository != null) {
            repository.close();
        }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
