# JavaFX Loan Planner

> A desktop planner that shows the real cost of a loan, month by month.

## Overview

JavaFX Loan Planner calculates constant monthly payments and the full amortization schedule of a loan. It compares capital with interest for each year and shows how much time and money an extra monthly payment saves. Results are estimates for planning and do not replace a lender's offer.

## Project Objectives

- Make the cost of borrowing easy to understand.
- Show the effect of the rate, the duration and extra payments immediately.
- Use decimal arithmetic rounded to the currency on every line.

## Features

- Amount, yearly rate, duration and extra payment set by slider or keyboard
- Monthly payment, total repaid and total interest
- Time and interest saved by extra payments
- Stacked yearly chart with details on hover
- Yearly and monthly repayment schedules
- Display in TND, EUR or USD with the correct number of decimals
- Export of the monthly schedule as CSV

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

Settings sit on a deep aubergine panel `#3B1F3F`, while results read on white. Mustard `#E0A526` marks interest and interactive controls; purple `#5C2A66` marks capital. The monthly payment is the largest text on screen because it answers the main question.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Loan` | Validated loan terms |
| `Payment` | One line of a schedule |
| `Schedule` | Amortization, totals, yearly grouping and CSV output |
| `YearChart` | Canvas chart with hover details |
| `LoanPlannerApp` | Window, controls and events |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-LoanPlanner` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Move the sliders or type exact values. Select **By year** or **By month** to change the schedule, and use **Export schedule as CSV** to save it.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-LoanPlanner/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/loanplanner/
│   ├── Loan.java
│   ├── Payment.java
│   ├── Schedule.java
│   ├── YearChart.java
│   └── LoanPlannerApp.java
├── src/main/resources/com/devdhia/loanplanner/
│   ├── icon.png
│   └── styles.css
├── src/test/java/com/devdhia/loanplanner/
│   └── ScheduleTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Slider limits and initial values are set in `LoanPlannerApp.java`. Changing the currency changes display and rounding only; no exchange rate is applied.

## Screenshots & Preview

**Loan with an extra monthly payment**

![Loan with an extra monthly payment](docs/screenshots/main.png)

**Monthly schedule in a smaller window**

![Monthly schedule in a smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- The schedule is recalculated in memory after each change.
- `TableView` reuses its rows, so long monthly schedules scroll smoothly.
- The chart uses one canvas instead of many scene nodes.

## Responsive Design

The window opens at 1080 by 740 pixels and can be reduced to 860 by 620. The chart and table follow the window width, and the settings panel scrolls when needed. The project is intended for desktop use.

## Security

Loan terms are validated before calculation. Data stays in memory and is written only to the CSV file selected by the user. The application makes no network request.

## Future Improvements

- Compare two loan offers side by side.
- Include insurance and administration fees.
- Support a rate that changes during the loan.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
