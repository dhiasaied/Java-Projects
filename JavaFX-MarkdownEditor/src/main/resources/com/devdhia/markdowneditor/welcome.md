# Release checklist

Write on the left, read on the right. The preview is drawn with **native JavaFX nodes**, so it needs *no browser engine*.

## Before the release

- [x] Freeze the feature list
- [x] Update `pom.xml` to the new version
- [ ] Read the installation guide on a clean computer
- [ ] Ask one person who has never used the application to try it

> A release is finished when somebody else can install it without calling you.

## Commands

```
mvn clean test
mvn javafx:run
```

## Supported elements

| Element | Syntax |
|---|---|
| Bold | `**text**` |
| Italic | `*text*` |
| Strikethrough | ~~like this~~ |
| Link | [JavaFX](https://openjfx.io) |

1. Numbered lists
2. Nested lists
  - with two spaces
3. Rules, quotes and tables
