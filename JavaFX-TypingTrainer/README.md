# JavaFX Typing Trainer

> Typing practice with live results and a keyboard that shows missed keys.

## Overview

JavaFX Typing Trainer measures speed and accuracy on short original passages. A drawn keyboard indicates the next key and colours missed keys in red, darker after repeated errors.

## Project Objectives

- Improve typing through short sessions.
- Show precisely which keys need practice.
- Measure results with clear rules.

## Features

- Five original English passages, including one with every letter
- Live speed, accuracy and time
- Correct, wrong and current characters distinguished in the text
- Corrections allowed, with the error kept in the accuracy
- Error map on a QWERTY or AZERTY keyboard
- Keys to practise listed at the end
- Best speed of the current session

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

A neutral grey page, white keys and one blue accent `#2A6FDB` keep attention on the text. Wrong characters are both red and underlined, so missed spaces remain visible.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `TypingSession` | Input, speed, accuracy and missed keys |
| `KeyboardLayout` | QWERTY and AZERTY rows |
| `Passages` | Practice texts |
| `KeyboardView` | Keyboard and error map |
| `TypingTrainerApp` | Window, passage and results |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-TypingTrainer` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Start typing; the timer begins with the first key. Press Escape to restart and Enter to open the next passage after finishing.

Run the 5 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-TypingTrainer/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/typingtrainer/
│   ├── TypingSession.java
│   ├── KeyboardLayout.java
│   ├── Passages.java
│   ├── KeyboardView.java
│   └── TypingTrainerApp.java
├── src/main/resources/com/devdhia/typingtrainer/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/typingtrainer/
│   └── TypingSessionTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Passages are stored in `Passages.java`. The layout selector changes the displayed keyboard only; typing follows the operating system layout.

## Screenshots & Preview

**Session in progress with missed keys**

![Session in progress with missed keys](docs/screenshots/main.png)

**AZERTY keyboard in a smaller window**

![AZERTY keyboard in a smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Only characters whose state changes receive a new style.
- The keyboard is drawn on one canvas.
- Figures are refreshed four times per second.

## Responsive Design

The window opens at 980 by 740 pixels and can be reduced to 760 by 660. The passage wraps and the keyboard scales. The project is intended for desktop use.

## Security

Keys are processed only while the passage has focus and are never recorded on disk or sent over a network. Results disappear when the application closes.

## Future Improvements

- Save progress between sessions.
- Import a custom text.
- Generate exercises from missed keys.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
