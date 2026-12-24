# Java Projects

> Fourteen independent JavaFX desktop applications, each with a clear purpose, a tested core and its own visual identity.

## Overview

This repository brings together 14 desktop applications for productivity, finance, design, writing, learning and leisure. Each folder is a complete Maven project that can be compiled, tested, launched and reused without the others.

The applications share the same technical foundation and code organisation, while each interface has its own layout and colour palette. All of them work offline once their dependencies have been downloaded.

| Application | Purpose |
|---|---|
| [Unit Converter](JavaFX-UnitConverter/README.md) | Converts measurements with a draggable double ruler |
| [Loan Planner](JavaFX-LoanPlanner/README.md) | Shows the real cost of a loan, month by month |
| [Password Generator](JavaFX-PasswordGenerator/README.md) | Creates strong passwords and memorable passphrases |
| [Contrast Checker](JavaFX-ContrastChecker/README.md) | Tests text and background colours against WCAG 2 |
| [Kanban Board](JavaFX-KanbanBoard/README.md) | Organises tasks in four workflow columns |
| [Habit Tracker](JavaFX-HabitTracker/README.md) | Records daily habits on a monthly grid |
| [Focus Timer](JavaFX-FocusTimer/README.md) | Alternates focus sessions and breaks with a draggable dial |
| [Sorting Visualizer](JavaFX-SortingVisualizer/README.md) | Compares two sorting algorithms on the same data |
| [Sudoku](JavaFX-Sudoku/README.md) | Generates puzzles with exactly one solution |
| [Markdown Editor](JavaFX-MarkdownEditor/README.md) | Edits Markdown with a live native preview |
| [Invoice Maker](JavaFX-InvoiceMaker/README.md) | Prepares invoices on a live A4 page |
| [Morse Trainer](JavaFX-MorseTrainer/README.md) | Teaches Morse code through text, sound and keying |
| [Typing Trainer](JavaFX-TypingTrainer/README.md) | Measures typing speed, accuracy and missed keys |
| [Book Library](JavaFX-BookLibrary/README.md) | Manages a personal book collection on a drawn shelf |

## Project Objectives

- Build focused desktop tools that each solve one clear problem.
- Give every application an interface suited to its subject instead of a shared template.
- Keep calculations and business rules separate from the user interface.
- Verify the core logic with automated tests.
- Keep each project small, independent and easy to study.

## Features

| Category | Highlights |
|---|---|
| Productivity | Drag-and-drop task board with a work-in-progress limit, habit streaks, focus and break intervals |
| Finance | Loan schedules with CSV export, invoices with several VAT rates, discount, stamp duty and printing |
| Design and security | WCAG contrast checks, secure random passwords with an entropy estimate |
| Writing and reading | Markdown preview, outline and HTML export, searchable book collection with ratings and reading status |
| Learning | Sorting animations that can be rewound, Morse playback and decoding, typing error map for QWERTY and AZERTY |
| Leisure | Sudoku with three levels, notes, hints and undo |

The complete feature list of each application is available in its own README.

## Technologies Used

| Technology | Usage | Projects |
|---|---|---|
| Java 17 | Application language | All |
| JavaFX 21.0.5 | Desktop interface | All |
| CSS | Visual styling | All |
| Maven | Dependency management and build | All |
| JavaFX Maven Plugin 0.0.8 | Application launch | All |
| JUnit 5.11.4 | Unit tests | All |
| Java Sound API | Synthesized tones | Focus Timer, Morse Trainer |
| FXML | Declarative view | Book Library |
| SQLite JDBC 3.47.1.0 | Embedded database | Book Library |
| SLF4J NOP 1.7.36 | Silent logging for the database driver | Book Library |

## UI/UX Design

Each interface starts from an object or a gesture related to its subject: a ruler for conversions, a dial for time, a paper tape for Morse code and a shelf for books.

The collection follows a few common principles:

- A distinct palette of flat colours for each application
- One visual focus and one clearly identified main action per window
- Immediate feedback while editing, with specific messages for invalid input
- Visible keyboard focus and shortcuts where they speed up the task
- Text or shape used alongside colour for important states

## Project Architecture

The 14 projects are independent: there is no parent Maven project and no shared module. They follow the same structure:

| Layer | Responsibility |
|---|---|
| Application class | Creates the window, connects controls and handles events |
| Custom views | Draw specific elements such as the dial, shelf, tape or keyboard, when needed |
| Core classes | Contain calculations, rules and state without JavaFX code |
| Storage classes | Read and write local data, when the application saves it |
| Resources | Contain the style sheet, icon and other bundled files |
| Tests | Verify the core classes with JUnit |

Book Library also separates its FXML view, controller and database repository.

## Installation

**Requirements**

- JDK 17 or later
- Maven
- A graphical desktop environment
- An internet connection for the first dependency download

Check the installed versions:

```bash
java -version
mvn -version
```

From the root of the repository, compile the project of your choice:

```bash
mvn -f JavaFX-Sudoku/pom.xml clean compile
```

## Getting Started

Launch an application from the root of the repository:

```bash
mvn -f JavaFX-Sudoku/pom.xml javafx:run
```

Or from its own folder:

```bash
cd JavaFX-Sudoku
mvn javafx:run
```

Replace `JavaFX-Sudoku` with the folder of another application.

**Run the tests**

The collection contains 91 unit tests. To test one project:

```bash
mvn -f JavaFX-Sudoku/pom.xml test
```

To test every project with Bash:

```bash
for project in JavaFX-*; do mvn -f "$project/pom.xml" test; done
```

To test every project with PowerShell:

```powershell
Get-ChildItem -Directory JavaFX-* | ForEach-Object { mvn -f "$($_.FullName)\pom.xml" test }
```

## Project Structure

```text
java-projects/
├── JavaFX-BookLibrary/
├── JavaFX-ContrastChecker/
├── JavaFX-FocusTimer/
├── JavaFX-HabitTracker/
├── JavaFX-InvoiceMaker/
├── JavaFX-KanbanBoard/
├── JavaFX-LoanPlanner/
├── JavaFX-MarkdownEditor/
├── JavaFX-MorseTrainer/
├── JavaFX-PasswordGenerator/
├── JavaFX-SortingVisualizer/
├── JavaFX-Sudoku/
├── JavaFX-TypingTrainer/
├── JavaFX-UnitConverter/
└── README.md
```

Each project uses the standard Maven layout:

```text
JavaFX-<Name>/
├── docs/screenshots/
├── src/
│   ├── main/
│   │   ├── java/com/devdhia/<name>/
│   │   └── resources/com/devdhia/<name>/
│   └── test/java/com/devdhia/<name>/
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No configuration is required. Java, JavaFX and the main class are defined in each `pom.xml`, and the visual theme in each `styles.css`.

Three applications save their data automatically. Their storage folder can be changed with an optional environment variable:

| Application | Variable | Default folder in the user's home directory |
|---|---|---|
| Kanban Board | `KANBAN_DATA_DIR` | `.devdhia/kanban-board` |
| Habit Tracker | `HABIT_DATA_DIR` | `.devdhia/habit-tracker` |
| Book Library | `LIBRARY_DATA_DIR` | `.devdhia/book-library` |

## Screenshots & Preview

| | |
|---|---|
| **Unit Converter**<br>![Unit Converter](JavaFX-UnitConverter/docs/screenshots/main.png) | **Loan Planner**<br>![Loan Planner](JavaFX-LoanPlanner/docs/screenshots/main.png) |
| **Password Generator**<br>![Password Generator](JavaFX-PasswordGenerator/docs/screenshots/main.png) | **Contrast Checker**<br>![Contrast Checker](JavaFX-ContrastChecker/docs/screenshots/main.png) |
| **Kanban Board**<br>![Kanban Board](JavaFX-KanbanBoard/docs/screenshots/main.png) | **Habit Tracker**<br>![Habit Tracker](JavaFX-HabitTracker/docs/screenshots/main.png) |
| **Focus Timer**<br>![Focus Timer](JavaFX-FocusTimer/docs/screenshots/main.png) | **Sorting Visualizer**<br>![Sorting Visualizer](JavaFX-SortingVisualizer/docs/screenshots/main.png) |
| **Sudoku**<br>![Sudoku](JavaFX-Sudoku/docs/screenshots/main.png) | **Markdown Editor**<br>![Markdown Editor](JavaFX-MarkdownEditor/docs/screenshots/main.png) |
| **Invoice Maker**<br>![Invoice Maker](JavaFX-InvoiceMaker/docs/screenshots/main.png) | **Morse Trainer**<br>![Morse Trainer](JavaFX-MorseTrainer/docs/screenshots/playing.png) |
| **Typing Trainer**<br>![Typing Trainer](JavaFX-TypingTrainer/docs/screenshots/main.png) | **Book Library**<br>![Book Library](JavaFX-BookLibrary/docs/screenshots/main.png) |

## Video Presentation

No video presentation is currently available for this collection.

## Performance & Optimization

- The interfaces use native JavaFX controls and drawing, without an embedded browser.
- Sorting runs are recorded once as reversible steps, so replaying does not sort the data again.
- The Sudoku solver starts with the most constrained cell and represents candidates with bit masks.
- The Markdown preview waits for a short pause in typing before updating.
- Tones are generated on background threads to keep the interface responsive.
- The book collection is searched directly by the embedded database.

## Responsive Design

The applications are designed for desktop screens. Every window can be resized and defines a minimum size, from 640 to 980 pixels wide and from 460 to 660 pixels high depending on the application. Layouts, drawings and text adapt to the available space, and scrolling is provided where content may exceed the window.

These projects do not target phones or tablets.

## Security

- The applications do not send data over a network. Markdown Editor can open a web link in the default browser when the user clicks it.
- Passwords are generated with `SecureRandom` and are never saved.
- Book Library uses parameterised SQL queries.
- Markdown Editor escapes HTML and removes unsafe links during export.
- User input is validated before it is processed.
- Data saved by the applications is stored locally without encryption and should not include confidential information.

## Future Improvements

- Package the applications as desktop installers.
- Add automated interface tests.
- Run every test suite automatically with continuous integration.
- Offer additional interface languages.

Improvements specific to each application are listed in its own README.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
