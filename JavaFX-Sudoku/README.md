# JavaFX Sudoku

> A desktop Sudoku that generates puzzles with exactly one solution.

## Overview

JavaFX Sudoku creates a new puzzle at three difficulty levels and checks that it has a single solution. It offers pencil notes, hints, unlimited undo and complete keyboard control.

## Project Objectives

- Generate fair puzzles without a stored list.
- Provide the tools expected by regular players.
- Separate generation, solving and game state from the interface.

## Features

- Easy, medium and hard puzzles
- Unique solution verified during generation
- Pencil notes that update after each digit
- Highlighting of related cells and identical digits
- Repeated digits marked immediately
- Hints, erase and unlimited undo
- Digits disabled when all nine are placed
- Timer and completion animation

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

The board uses ink blue `#20304F` on white, with Georgia numerals in the style of printed puzzles. Yellow marks the selected cell, player digits are blue and conflicts are red. The completion wave starts from the last digit played.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Difficulty` | Number of clues per level |
| `Solver` | Backtracking search and solution count |
| `Puzzle` | Puzzle generation |
| `Game` | Digits, notes, undo, hints and conflicts |
| `SudokuApp` | Board, input and timer |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-Sudoku` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Move with the arrow keys and type 1 to 9. Press N for notes, Delete to erase and Ctrl+Z to undo. The on-screen buttons provide the same actions.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-Sudoku/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/sudoku/
│   ├── Difficulty.java
│   ├── Solver.java
│   ├── Puzzle.java
│   ├── Game.java
│   └── SudokuApp.java
├── src/main/resources/com/devdhia/sudoku/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/sudoku/
│   └── SudokuTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The target number of clues for each level is set in `Difficulty.java`. Difficulty reflects the number of clues, not the solving techniques required.

## Screenshots & Preview

**Puzzle with notes and a repeated digit**

![Puzzle with notes and a repeated digit](docs/screenshots/main.png)

**Smaller window**

![Smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- The solver fills the cell with the fewest candidates first.
- Rows, columns and boxes are represented by bit masks.
- The solution count stops as soon as a second solution is found.

## Responsive Design

The window opens at 960 by 680 pixels and can be reduced to 780 by 600. The board always remains square. The project is intended for desktop use.

## Security

The game stores no data and makes no network request.

## Future Improvements

- Save the current game.
- Rate difficulty from solving techniques.
- Add statistics per level.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
