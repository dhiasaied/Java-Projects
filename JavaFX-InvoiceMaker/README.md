# JavaFX Invoice Maker

> An invoice editor with a live A4 page and printing.

## Overview

JavaFX Invoice Maker creates one-page invoices with several VAT rates, a discount and a stamp duty. The A4 page beside the form is updated with every change and is the same page that is sent to the printer.

## Project Objectives

- Create a clear invoice quickly.
- Show the final page while it is being edited.
- Calculate totals with exact decimal arithmetic.

## Features

- Seller, client, number, issue date and due date
- Up to 14 lines with quantity, unit price and VAT rate
- VAT calculated separately for each rate
- Percentage discount and fixed stamp duty
- TND with three decimals, EUR and USD with two
- Live A4 preview
- Printing, including to a PDF printer when the system provides one
- Saving and opening of invoice files
- Invalid numbers highlighted before printing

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

The form occupies a light panel while the page rests on a dark blue desk `#1F3B4D`. The invoice uses one accent colour and a strong table header. Amber `#F5B841` is reserved for printing.

## Project Architecture

Business rules contain no JavaFX code, which allows them to be tested without opening a window.

| Class | Responsibility |
|---|---|
| `Line` | Invoiced item |
| `Invoice` | Invoice content |
| `Totals` | Subtotal, discount, VAT and total |
| `InvoiceFile` | Saving and opening |
| `InvoicePaper` | A4 page |
| `InvoiceMakerApp` | Form, preview and printing |

## Installation

**Requirements:** JDK 17 or later, Maven and a graphical desktop environment. Maven needs an internet connection the first time it downloads the dependencies.

Open a terminal in the `JavaFX-InvoiceMaker` folder and compile the project:

```bash
mvn clean compile
```

## Getting Started

```bash
mvn javafx:run
```

Replace the example values, check the page, then select **Print or save as PDF**.

Run the 7 unit tests with:

```bash
mvn test
```

## Project Structure

```text
JavaFX-InvoiceMaker/
├── docs/screenshots/
│   ├── main.png
│   └── small.png
├── src/main/java/com/devdhia/invoicemaker/
│   ├── Line.java
│   ├── Invoice.java
│   ├── Totals.java
│   ├── InvoiceFile.java
│   ├── InvoicePaper.java
│   └── InvoiceMakerApp.java
├── src/main/resources/com/devdhia/invoicemaker/
│   ├── icon.png
│   ├── paper.css
│   └── styles.css
├── src/test/java/com/devdhia/invoicemaker/
│   └── InvoiceTest.java
├── .gitignore
├── pom.xml
└── README.md
```

## Configuration

No environment variable is required. Java, JavaFX and the main class are configured in `pom.xml`, and the visual theme in `styles.css`. Currencies and example values are set in `InvoiceMakerApp.java`, and the page design in `paper.css`. Rates and stamp duty must be checked against the rules that apply to the issuer; the application does not verify legal requirements.

## Screenshots & Preview

**Form and A4 preview**

![Form and A4 preview](docs/screenshots/main.png)

**Smaller window**

![Smaller window](docs/screenshots/small.png)

## Video Presentation

No video presentation is currently available for this project.

## Performance & Optimization

- Amounts use `BigDecimal` and are rounded once per line and per VAT rate.
- The preview is a single scaled page.
- Only valid values trigger a new preview.

## Responsive Design

The window opens at 1160 by 780 pixels and can be reduced to 940 by 620. The page scales to the free space and the form scrolls. The project is intended for desktop use.

## Security

Numeric fields are validated and opened files are checked before use. Invoices are saved as unencrypted text at the location chosen by the user. The application makes no network request.

## Future Improvements

- Support invoices with several pages.
- Add a logo.
- Keep a list of clients.
- Package the application as a desktop installer.

## Author

Dhia Eddine Saied - Full Stack Developer and UI/UX Designer

* GitHub: [@dhiasaied](https://github.com/dhiasaied)
* LinkedIn: [saied-dhia](https://www.linkedin.com/in/saied-dhia)
* TikTok: [@devdhia](https://www.tiktok.com/@devdhia)

## License

© Dhia Eddine Saied — All Rights Reserved.
