# JavaFX Book Library

> A personal library stored in SQLite and displayed as a real shelf.

## Overview

JavaFX Book Library manages a personal collection. Books appear as spines whose thickness follows the number of pages and whose colour follows the genre. Information is stored in a local SQLite database.

## Project Objectives

- Replace a plain table with a familiar visual representation.
- Demonstrate FXML, a controller and a database repository.
- Keep the collection available offline.

## Features

- Shelf with spines generated from book data
- Creation, editing and deletion with confirmation
- Title, author, genre, pages, status and rating
- Search by title, author or genre
- Filter by reading status
- Number of books, finished books and pages read
- Optional set of 14 classics to start with

## Technologies Used

| Technology | Usage |
|---|---|
| Java 17 | Application language |
| JavaFX 21.0.5 | Desktop interface |
| FXML | Declarative main view |
| SQLite JDBC 3.47.1.0 | Embedded database |
| SLF4J NOP 1.7.36 | Silent logging for the database driver |
| CSS | Visual styling |
| Maven | Dependency management and build |
| JavaFX Maven Plugin 0.0.8 | Application launch |
| JUnit 5.11.4 | Unit tests |

## UI/UX Design

Dark green walls `#24483E`, a wooden shelf and Georgia text suggest a reading room. The selected book rises from the row. The form remains visible on a paper-coloured panel.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Book` | Validated book data |
| `Status` | Reading status |
| `BookRepository` | SQLite queries |
| `SampleBooks` | Optional classics |
| `ShelfView` | Shelf and spine layout |
| `LibraryController` | FXML controller |
| `BookLibraryApp` | Database and window startup |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-BookLibrary` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Fill in the form and select **Save book**, or add the sample classics. Click a spine to edit it. Page counts of the samples are approximate because they vary between editions.

Run the 6 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-BookLibrary/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/booklibrary/
│   ├── Book.java
│   ├── Status.java
│   ├── BookRepository.java
│   ├── SampleBooks.java
│   ├── ShelfView.java
│   ├── LibraryController.java
│   └── BookLibraryApp.java
├── src/main/resources/com/devdhia/booklibrary/
│   ├── icon.png
│   ├── library.fxml
│   └── styles.css
├── src/test/java/com/devdhia/booklibrary/
│   └── BookRepositoryTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

| Environment variable | Purpose | Default |
|---|---|---|
| `LIBRARY_DATA_DIR` | Folder in which data is stored | `.devdhia/book-library` in the user's home directory |

The variable is optional. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The layout is defined in `library.fxml`. The database is stored in `library.db` and created on first launch.

## Screenshots & Preview

**Shelf with the sample classics**

![Shelf with the sample classics](docs/screenshots/main.png)

**Search and form validation in a smaller window**

![Search and form validation in a smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- SQLite runs inside the application, without a server.
- The shelf is rebuilt only when its content, selection or width changes.
- Searches are performed by the database.

## Responsive Design

The window opens at 1120 by 740 pixels and can be reduced to 820 by 620. Books move to a new shelf when a row is full. The project is intended for desktop use.

## Security

All queries use bound parameters, and values are validated in Java and by database constraints. The database is local and unencrypted. The application makes no network request.

## Future Improvements

- Add cover images.
- Record loans and reading dates.
- Import and export the library as CSV.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
