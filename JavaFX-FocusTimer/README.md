# JavaFX Focus Timer

> A focus timer controlled by a large draggable dial.

## Overview

JavaFX Focus Timer alternates focus intervals with short and long breaks. A drawn 60-minute dial shows the remaining time as a shrinking wedge and can be dragged to choose the duration.

## Project Objectives

- Make remaining time readable from a distance.
- Reduce the setup to a single gesture.
- Keep countdown rules testable without waiting.

## Features

- Focus, short break and long break phases
- Duration from 1 to 60 minutes, set by dragging the dial or with the arrow keys
- Start, pause, resume, reset and skip
- Long break after every four completed focus intervals
- Optional two-note sound synthesized by the application
- Session log with task name, end time and duration
- Remaining time displayed in the window title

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

The whole window changes from red `#B83220` during focus to teal `#14615C` during breaks. The cream dial recalls a kitchen timer, and the digital clock gives the exact value beside it.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Phase` | Interval types and default durations |
| `FocusTimer` | Countdown and phase order |
| `Chime` | Sound synthesis |
| `DialView` | Dial drawing and drag interaction |
| `FocusTimerApp` | Window, clock and session log |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-FocusTimer` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Drag the dial, name the task, then select **Start** or press Space. The next phase is prepared automatically and waits for confirmation.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-FocusTimer/
├── docs/screenshots/
│   ├── main.png
│   └── break.png
├── src/main/java/com/devdhia/focustimer/
│   ├── Phase.java
│   ├── FocusTimer.java
│   ├── Chime.java
│   ├── DialView.java
│   └── FocusTimerApp.java
├── src/main/resources/com/devdhia/focustimer/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/focustimer/
│   └── FocusTimerTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Default durations are set in `Phase.java`, and the long-break frequency in `FocusTimer.java`.

## Screenshots & Preview

**Focus phase**

![Focus phase](docs/screenshots/main.png)

**Short break**

![Short break](docs/screenshots/break.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Elapsed time is measured from the system clock, so a slow frame does not delay the countdown.
- The interface is refreshed at most ten times per second.
- The sound is generated on a separate thread.

## Responsive Design

The window opens at 960 by 620 pixels and can be reduced to 780 by 560. The dial scales with the window. The project is intended for desktop use.

## Security

The task name and session log stay in memory and disappear when the application closes. The application writes no file and makes no network request.

## Future Improvements

- Save the session history.
- Add a daily goal.
- Show a system notification at the end of an interval.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
