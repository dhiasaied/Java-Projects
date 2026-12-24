# JavaFX Markdown Editor

> A Markdown editor with a live preview built from native JavaFX nodes.

## Overview

JavaFX Markdown Editor displays the source and the formatted document side by side. The parser is written for this project and the preview uses native JavaFX text, without an embedded browser. Documents can be exported as standalone HTML pages.

## Project Objectives

- Offer a focused writing tool that starts with a clear example.
- Demonstrate a complete parser, from text to interface and HTML.
- Export clean and safe HTML.

## Features

- Live preview updated while typing
- Headings, bold, italic, strikethrough, code and links
- Ordered, unordered, nested and task lists
- Tables, quotes, code blocks and horizontal rules
- Outline that jumps to a heading
- Formatting buttons and shortcuts
- Word count and reading time
- Open, save and HTML export
- Warning before losing unsaved changes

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

The writing side is pale green-grey and the reading side is white, separated by an adjustable divider. A dark teal bar `#0B4F4A` holds the commands, and quotes use a highlighter yellow.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Span` | Formatted run of text |
| `Block` | Block-level document elements |
| `InlineParser` | Emphasis, code and links |
| `MarkdownParser` | Blocks, lists and tables |
| `HtmlExporter` | Escaped HTML output |
| `PreviewRenderer` | Native preview |
| `MarkdownEditorApp` | Window, files and commands |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-MarkdownEditor` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Write in the left panel. Use Ctrl+B for bold, Ctrl+I for italic, Ctrl+O to open and Ctrl+S to save.

Run the 8 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-MarkdownEditor/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/markdowneditor/
│   ├── Span.java
│   ├── Block.java
│   ├── InlineParser.java
│   ├── MarkdownParser.java
│   ├── HtmlExporter.java
│   ├── PreviewRenderer.java
│   └── MarkdownEditorApp.java
├── src/main/resources/com/devdhia/markdowneditor/
│   ├── icon.png
│   ├── styles.css
│   └── welcome.md
├── src/test/java/com/devdhia/markdowneditor/
│   └── MarkdownTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. The initial document is `welcome.md`, and the exported page style is defined in `HtmlExporter.java`. The editor supports a practical subset of Markdown; images, reference links and raw HTML are not rendered.

## Screenshots & Preview

**Editor and live preview**

![Editor and live preview](docs/screenshots/main.png)

**Quote and table in a smaller window**

![Quote and table in a smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- The preview waits 120 milliseconds after the last change before updating.
- Parsing is performed in memory.
- No browser engine is loaded.

## Responsive Design

The window opens at 1140 by 740 pixels and can be reduced to 820 by 500. The divider adjusts the share of each panel and text wraps. The project is intended for desktop use.

## Security

HTML in the source is escaped during export, and links with unsafe schemes such as `javascript:` are removed. Files are read or written only when chosen by the user. Web links open in the default browser after a click.

## Future Improvements

- Add image support.
- Synchronise scrolling between both panels.
- Add find and replace.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
