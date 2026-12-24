# JavaFX Contrast Checker

> A desktop tool for testing text and background colours against WCAG 2.

## Overview

JavaFX Contrast Checker measures the contrast ratio of two colours and shows the result on a live specimen. When a pair fails, it proposes the closest text colour that passes while keeping the original hue and saturation.

## Project Objectives

- Help designers and developers choose readable colours.
- Show the result in context as well as in numbers.
- Turn a failed test into a usable alternative.

## Features

- Contrast ratio calculated with the WCAG 2 formula
- Five results covering AA, AAA, body text, large text and controls
- Hexadecimal fields and hue, saturation and lightness sliders
- Closest passing colour for AA and AAA
- Approximate protanopia, deuteranopia and tritanopia previews
- Colour swap and CSS copy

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

The tested pair fills most of the window with an oversized ratio, a heading, body text, a caption, a button and an icon. Tools remain in a neutral grey panel so they do not influence colour perception. Results use the words Pass and Fail in addition to colour.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Rgb` | Hexadecimal parsing and HSL conversion |
| `Contrast` | Luminance, ratio, levels and suggestions |
| `Vision` | Colour vision simulation matrices |
| `ColorEditor` | Reusable field and slider control |
| `ContrastCheckerApp` | Specimen, results and events |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-ContrastChecker` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Enter two hexadecimal colours or move the sliders. Select a suggested colour to apply it.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-ContrastChecker/
├── docs/screenshots/
│   ├── main.png
│   └── fixed.png
├── src/main/java/com/devdhia/contrastchecker/
│   ├── Rgb.java
│   ├── Contrast.java
│   ├── Vision.java
│   ├── ColorEditor.java
│   └── ContrastCheckerApp.java
├── src/main/resources/com/devdhia/contrastchecker/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/contrastchecker/
│   └── ContrastTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The initial colours are set in `ContrastCheckerApp.java`, and the tested levels are declared in the `Contrast.Level` enumeration.

## Screenshots & Preview

**Pair that fails for body text**

![Pair that fails for body text](docs/screenshots/main.png)

**Same pair after applying the AA suggestion**

![Same pair after applying the AA suggestion](docs/screenshots/fixed.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Every change updates existing nodes instead of rebuilding the interface.
- The colour search is limited to 1,000 lightness steps.
- All calculations run locally in memory.

## Responsive Design

The window opens at 1060 by 700 pixels and can be reduced to 820 by 620. The specimen adapts to the free width and the tools panel scrolls. The project is intended for desktop use.

## Security

Colour input is validated before use. The application stores nothing and makes no network request. It writes to the clipboard only when **Copy CSS** is selected.

## Future Improvements

- Save and compare several colour pairs.
- Support semi-transparent text colours.
- Import a full palette and test every combination.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
