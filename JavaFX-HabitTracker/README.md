# JavaFX Habit Tracker

> A monthly habit grid where consecutive days join into a single bar.

## Overview

JavaFX Habit Tracker records daily habits on a monthly grid. Each completed day is a coral shape, and consecutive days merge into a continuous bar, so regular practice becomes visible without reading numbers.

## Project Objectives

- Make daily tracking possible with one click.
- Show consistency visually.
- Keep the full history on the user's computer.

## Features

- One row per habit and one cell per day
- Consecutive days joined into a bar
- Current and best streak for every habit
- Current streak kept until the end of the day
- Monthly completion rate
- Navigation through previous months
- Renaming and deletion from the habit name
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

Mint `#D5EADF`, dark green `#12372A` and coral `#F2684A` create a calm page in which completed days stand out. Future days are dimmed and cannot be selected. Every cell can be reached with the keyboard and has a description for assistive technologies.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Habit` | Completed days, streaks and monthly count |
| `HabitFile` | Loading and safe saving |
| `HabitTrackerApp` | Month grid, navigation and events |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-HabitTracker` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Name a habit at the bottom of the window, select **Add habit**, then click the days on which it was completed. Click a habit name to rename or delete it.

Run the 6 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-HabitTracker/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/habittracker/
│   ├── Habit.java
│   ├── HabitFile.java
│   └── HabitTrackerApp.java
├── src/main/resources/com/devdhia/habittracker/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/habittracker/
│   └── HabitTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

| Environment variable | Purpose | Default |
|---|---|---|
| `HABIT_DATA_DIR` | Folder in which data is stored | `.devdhia/habit-tracker` in the user's home directory |

The variable is optional. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The history is stored in `habits.tsv`.

## Screenshots & Preview

**Current month with sample habits**

![Current month with sample habits](docs/screenshots/main.png)

**Previous month in a smaller window**

![Previous month in a smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Dates are kept in a sorted set, which makes monthly counts and streaks inexpensive.
- Only the displayed month is drawn.
- The history file is replaced in one step after each change.

## Responsive Design

The window opens at 1160 by 640 pixels and can be reduced to 980 by 460. Day cells adapt to the width and the list scrolls when there are many habits. The project is intended for desktop use.

## Security

Habits remain on the computer in an unencrypted text file. The application makes no network request. If the file is damaged, saving is disabled so that it is never overwritten.

## Future Improvements

- Support weekly goals.
- Add a yearly view.
- Export the history as CSV.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
