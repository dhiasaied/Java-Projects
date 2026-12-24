# JavaFX Sorting Visualizer

> Two sorting algorithms, the same data, one operation at a time.

## Overview

JavaFX Sorting Visualizer runs two algorithms side by side on identical data. Every comparison and move is recorded, so the animation can be paused, replayed, stepped through or rewound.

## Project Objectives

- Explain sorting algorithms through direct comparison.
- Show how the initial order influences the amount of work.
- Provide precise control over the animation.

## Features

- Bubble, selection, insertion, Shell, heap, merge and quicksort
- Two algorithms displayed together
- Shuffled, nearly sorted, reversed and few-value datasets
- From 10 to 150 values
- Speed from 1 to about 2,000 steps per second
- Timeline with forward and backward steps
- Live counters for comparisons and moves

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

Sand-coloured bars `#E9C46A` stand on a dark blue background `#101C2C`. Blue marks a comparison, coral marks a move and green marks a finished run; a permanent legend explains the colours.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Step` | Reversible elementary operation |
| `Recorder` | Array that records every operation |
| `Algorithm` | Seven sorting algorithms |
| `Playback` | Position, rewind and counters |
| `Dataset` | Initial orders |
| `LaneView` | Bars and counters of one algorithm |
| `SortingVisualizerApp` | Controls and animation |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-SortingVisualizer` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Choose an algorithm in each lane and select **Play** or press Space. Drag the timeline to inspect any moment.

Run the 5 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-SortingVisualizer/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/sortingvisualizer/
│   ├── Step.java
│   ├── Recorder.java
│   ├── Algorithm.java
│   ├── Playback.java
│   ├── Dataset.java
│   ├── LaneView.java
│   └── SortingVisualizerApp.java
├── src/main/resources/com/devdhia/sortingvisualizer/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/sortingvisualizer/
│   └── AlgorithmTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Limits for speed and size are set in `SortingVisualizerApp.java`. An algorithm is added by writing one method in `Algorithm.java`.

## Screenshots & Preview

**Quicksort compared with insertion sort**

![Quicksort compared with insertion sort](docs/screenshots/main.png)

**Smaller window**

![Smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Runs are recorded once, then replayed without sorting again.
- Reversible steps avoid storing a copy of the array for each frame.
- Each lane is drawn on one canvas.

## Responsive Design

The window opens at 1080 by 760 pixels and can be reduced to 910 by 600. Bars adapt to the available width and height. The project is intended for desktop use.

## Security

The application works with generated numbers only. It reads no file, stores nothing and makes no network request.

## Future Improvements

- Accept a custom list of values.
- Display the source code of the current algorithm.
- Add counting and radix sort.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
