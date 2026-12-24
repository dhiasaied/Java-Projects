# JavaFX Password Generator

> A desktop generator for strong passwords and memorable passphrases.

## Overview

JavaFX Password Generator creates random passwords and word-based passphrases on the user's computer. Each character is displayed on a tile coloured by family, and the strength is expressed in bits of entropy together with an estimated guessing time.

## Project Objectives

- Generate secrets with a cryptographically strong random source.
- Explain strength with a measurable value.
- Avoid leaving secrets on disk or in the clipboard.

## Features

- Passwords from 8 to 40 characters
- Passphrases from 3 to 10 words with four separators
- Lowercase, uppercase, digit and symbol families
- At least one character from every selected family
- Option to avoid look-alike characters
- Entropy meter and estimated guessing time
- Clipboard cleared after 30 seconds and when the application closes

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

The interface uses a warm pink `#F2C9BF` with dark brown `#2B1B17`. Colour has a function: white, brown, blue `#1F5FA8` and red `#B3261E` tiles identify character families, and the same colours appear beside the options.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `CharacterSet` | Character families and look-alike filtering |
| `PasswordGenerator` | Random generation and entropy |
| `Strength` | Rating and guessing-time estimate |
| `PasswordGeneratorApp` | Window, tiles, clipboard and events |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-PasswordGenerator` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Choose **Password** or **Passphrase**, adjust the length, then select **Copy to clipboard**.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-PasswordGenerator/
├── docs/screenshots/
│   ├── main.png
│   └── phrase.png
├── src/main/java/com/devdhia/passwordgenerator/
│   ├── CharacterSet.java
│   ├── PasswordGenerator.java
│   ├── Strength.java
│   └── PasswordGeneratorApp.java
├── src/main/resources/com/devdhia/passwordgenerator/
│   ├── icon.png
│   ├── styles.css
│   └── words.txt
├── src/test/java/com/devdhia/passwordgenerator/
│   └── PasswordGeneratorTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The passphrase vocabulary is stored in `words.txt`; the entropy calculation adapts to its size. The clipboard delay is the `CLIPBOARD_LIFETIME` constant in `PasswordGeneratorApp.java`.

## Screenshots & Preview

**Password mode**

![Password mode](docs/screenshots/main.png)

**Passphrase mode**

![Passphrase mode](docs/screenshots/phrase.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Generation is performed in memory.
- The word list is loaded once at startup.
- Short fade transitions animate only the tiles being replaced.

## Responsive Design

The window opens at 860 by 680 pixels and can be reduced to 640 by 560. Tiles wrap to new lines and the page scrolls vertically. The project is intended for desktop use.

## Security

Secrets come from `SecureRandom` and are never saved or sent over a network. The clipboard is cleared only if it still contains the copied secret. A clipboard history tool or another application may still keep a copy, and secrets remain in application memory until they are released by Java. The word list is short, so passphrases need more words than with a standard diceware list; the displayed entropy accounts for this.

## Future Improvements

- Use a larger word list for stronger passphrases.
- Add custom symbol sets for restrictive websites.
- Test the strength of an existing password locally.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
