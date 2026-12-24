# JavaFX Unit Converter

> A desktop unit converter built around a draggable double ruler.

## Overview

JavaFX Unit Converter converts values across seven families of units: length, mass, temperature, volume, area, speed and data. A drawn ruler places the source unit on its top edge and the target unit on its bottom edge, so the relationship between both scales is visible at a glance.

## Project Objectives

- Offer fast, accurate conversion without a network connection.
- Make the relationship between two units visual, not only numerical.
- Keep conversion rules independent from the interface and covered by tests.

## Features

- Seven categories and 39 units
- Double ruler that changes the value when dragged
- Table showing the same value in every unit of the category
- Swap button that exchanges both units and carries the result over
- Dot or comma accepted as decimal separator
- Visual error state for invalid input and a notice below absolute zero
- Copy result with a button or the Enter key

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

The palette borrows from workshop tools: ruler yellow `#F5C84C`, dark green `#16211C` and a red cursor `#D9431E` on a pale grey-green background. The ruler is the centrepiece; every other element stays quiet. Fields and buttons have a visible focus state for keyboard use.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Unit` | Conversion factor and offset of one unit |
| `Category` | Unit families and their default pairs |
| `Converter` | Conversion, parsing, formatting and tick spacing |
| `RulerView` | Canvas drawing and drag interaction |
| `UnitConverterApp` | Window, controls and events |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-UnitConverter` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Choose a category, type a value and select the two units. Drag the ruler to explore nearby values.

Run the 6 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-UnitConverter/
├── docs/screenshots/
│   ├── main.png
│   └── temp.png
├── src/main/java/com/devdhia/unitconverter/
│   ├── Unit.java
│   ├── Category.java
│   ├── Converter.java
│   ├── RulerView.java
│   └── UnitConverterApp.java
├── src/main/resources/com/devdhia/unitconverter/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/unitconverter/
│   └── ConverterTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Units are declared in `Category.java`; adding one only requires a name, a symbol and a factor relative to the base unit.

## Screenshots & Preview

**Length conversion**

![Length conversion](docs/screenshots/main.png)

**Temperature conversion**

![Temperature conversion](docs/screenshots/temp.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Conversions are direct arithmetic operations in memory.
- Only the visible part of the ruler is drawn on a single canvas.
- Results are limited to eight significant digits to remove floating-point noise.

## Responsive Design

The window opens at 980 by 660 pixels and can be reduced to 760 by 600. The ruler redraws to the available width, and the workspace scrolls when space is short. The project is intended for desktop use.

## Security

Input is checked against a strict numeric pattern before parsing. The application stores nothing, opens no file and makes no network request. It writes to the clipboard only when a copy is requested.

## Future Improvements

- Add energy, pressure and time units.
- Remember the last category and units.
- Let users pin favourite conversions.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
