# JavaFX Kanban Board

> A desktop task board with drag and drop, due dates and a work-in-progress limit.

## Overview

JavaFX Kanban Board organises tasks in four columns: To do, In progress, Review and Done. Cards are moved with the mouse or the keyboard, and the board is saved on the computer after every change.

## Project Objectives

- Give one person or a small project a clear view of ongoing work.
- Encourage finishing tasks by making the work-in-progress limit visible.
- Keep board rules and storage separate from the interface.

## Features

- Four workflow columns with live counters
- Drag and drop between and inside columns, with an insertion marker
- Keyboard moves with Ctrl and the arrow keys, and Enter to edit
- Title, details, tag, priority and due date for each task
- Overdue dates highlighted
- Warning when more than three tasks are in progress
- Instant filter by title, details or tag
- Automatic saving after every change

## Technologies Used

| Technology | Usage |
|---|---|
| Java 17 | Application language |
| JavaFX 21.0.5 | Desktop interface |
| CSS | Visual styling |
| Maven | Dependency management and build |
| JavaFX Maven Plugin 0.0.8 | Application launch |
| JUnit 5.11.4 | Unit tests |

## UI/UX Design

A saturated blue background `#1F4FD8` holds pale columns and white cards, so attention goes to the tasks. Yellow `#FFC93C` is reserved for the main action. Overdue dates combine red text with the word Overdue, so colour is not the only signal.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Column` | Workflow columns and their limits |
| `Priority` | Task priorities |
| `Task` | Task data, overdue rule and text search |
| `Board` | Ordering, moves and limit check |
| `BoardFile` | Loading and safe saving |
| `TaskEditor` | Creation and editing form |
| `KanbanBoardApp` | Board, drag and drop and keyboard |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-KanbanBoard` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Select **New task**, fill in the form, then drag the card from one column to another. Click a card to edit or delete it.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-KanbanBoard/
├── docs/screenshots/
│   ├── main.png
│   └── editor.png
├── src/main/java/com/devdhia/kanbanboard/
│   ├── Column.java
│   ├── Priority.java
│   ├── Task.java
│   ├── Board.java
│   ├── BoardFile.java
│   ├── TaskEditor.java
│   └── KanbanBoardApp.java
├── src/main/resources/com/devdhia/kanbanboard/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/kanbanboard/
│   └── BoardTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

| Environment variable | Purpose | Default |
|---|---|---|
| `KANBAN_DATA_DIR` | Folder in which data is stored | `.devdhia/kanban-board` in the user's home directory |

The variable is optional. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Column names and limits are defined in `Column.java`. The board is stored in `board.tsv`.

## Screenshots & Preview

**Board with sample tasks**

![Board with sample tasks](docs/screenshots/main.png)

**Task form**

![Task form](docs/screenshots/editor.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Filtering and moves run on an in-memory list.
- The board file is written to a temporary file, then replaced in one step.
- Only plain text is stored, so the file stays small.

## Responsive Design

The window opens at 1120 by 700 pixels and can be reduced to 860 by 560. The four columns share the width, titles wrap and each column scrolls. The project is intended for desktop use.

## Security

Tasks remain on the computer in an unencrypted text file, so confidential information should not be stored there. The application makes no network request. If the file is damaged, saving is disabled so that it is never overwritten.

## Future Improvements

- Add several boards.
- Let users rename columns and change limits.
- Add an undo command for deletions.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
