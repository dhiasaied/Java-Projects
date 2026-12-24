# JavaFX Morse Trainer

> Write, hear and key Morse code on a paper tape.

## Overview

JavaFX Morse Trainer translates text into Morse code, plays it at an adjustable speed and prints it on a drawn paper tape. A second mode lets the user key words with the space bar and decodes the result.

## Project Objectives

- Teach Morse code through sound, image and gesture.
- Apply standard timing rules.
- Generate audio without external files.

## Features

- 48 letters, digits and punctuation marks
- Accented letters converted to their base letter
- Playback from 5 to 30 words per minute
- Adjustable pitch from 400 to 900 Hz
- Paper tape that follows playback
- Keying with Space or the mouse, decoded live
- Practice words with immediate feedback
- Character chart with sound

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

Olive `#2E3A2C`, brass `#D9A441` and paper `#EFE3C2` refer to telegraph equipment. The perforated tape crosses the full window and connects both modes.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Morse` | Code table, encoding, decoding and timing |
| `Keyer` | Conversion of key presses into signs |
| `Sounder` | Tone synthesis and playback |
| `TapeView` | Paper tape drawing |
| `MorseTrainerApp` | Modes, controls and practice |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-MorseTrainer` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Type a message and select **Play**. Choose **Practise keying**, then hold Space briefly for a dot and longer for a dash.

Run the 6 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-MorseTrainer/
├── docs/screenshots/
│   ├── playing.png
│   └── key.png
├── src/main/java/com/devdhia/morsetrainer/
│   ├── Morse.java
│   ├── Keyer.java
│   ├── Sounder.java
│   ├── TapeView.java
│   └── MorseTrainerApp.java
├── src/main/resources/com/devdhia/morsetrainer/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/morsetrainer/
│   └── MorseTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Practice words, speed and pitch limits are set in `MorseTrainerApp.java`. The dot length is 1,200 milliseconds divided by the speed.

## Screenshots & Preview

**Message during playback**

![Message during playback](docs/screenshots/playing.png)

**Keying practice**

![Keying practice](docs/screenshots/key.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Audio is synthesized on background threads.
- Five-millisecond fades prevent clicks at the start and end of each tone.
- Only visible marks are drawn on the tape.

## Responsive Design

The window opens at 960 by 720 pixels and can be reduced to 720 by 560. The character chart wraps and the page scrolls. The project is intended for desktop use.

## Security

Messages stay in memory. The application does not use the microphone, writes no file and makes no network request.

## Future Improvements

- Add a listening exercise.
- Export a message as a WAV file.
- Add spaced learning of characters.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
