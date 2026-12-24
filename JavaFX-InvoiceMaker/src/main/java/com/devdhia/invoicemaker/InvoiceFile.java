package com.devdhia.invoicemaker;

import java.io.IOException;
import java.io.Reader;
import java.io.Writer;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.DateTimeException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;
import java.util.Properties;

/** Saves and opens invoices as UTF-8 properties files. */
public final class InvoiceFile {

    private InvoiceFile() {
    }

    public static void save(Invoice invoice, Path path) throws IOException {
        Properties p = new Properties();
        p.setProperty("seller", invoice.seller());
        p.setProperty("client", invoice.client());
        p.setProperty("number", invoice.number());
        p.setProperty("date", invoice.date().toString());
        p.setProperty("due", invoice.due().toString());
        p.setProperty("currency", invoice.currency());
        p.setProperty("discount", invoice.discountPercent().toPlainString());
        p.setProperty("stamp", invoice.stampDuty().toPlainString());
        p.setProperty("notes", invoice.notes());
        p.setProperty("lines", String.valueOf(invoice.lines().size()));
        for (int i = 0; i < invoice.lines().size(); i++) {
            Line line = invoice.lines().get(i);
            p.setProperty("line." + i + ".description", line.description());
            p.setProperty("line." + i + ".quantity", line.quantity().toPlainString());
            p.setProperty("line." + i + ".price", line.unitPrice().toPlainString());
            p.setProperty("line." + i + ".vat", line.vatRate().toPlainString());
        }
        try (Writer writer = Files.newBufferedWriter(path)) {
            p.store(writer, "JavaFX Invoice Maker");
        }
    }

    public static Invoice open(Path path) throws IOException {
        Properties p = new Properties();
        try (Reader reader = Files.newBufferedReader(path)) {
            p.load(reader);
            int count = Integer.parseInt(required(p, "lines"));
            if (count < 0 || count > Invoice.MAX_LINES) {
                throw new IllegalArgumentException("Unexpected number of lines");
            }
            List<Line> lines = new ArrayList<>();
            for (int i = 0; i < count; i++) {
                lines.add(new Line(required(p, "line." + i + ".description"), number(p, "line." + i + ".quantity"),
                        number(p, "line." + i + ".price"), number(p, "line." + i + ".vat")));
            }
            String currency = required(p, "currency");
            Totals.decimals(currency);
            return new Invoice(required(p, "seller"), required(p, "client"), required(p, "number"),
                    LocalDate.parse(required(p, "date")), LocalDate.parse(required(p, "due")), currency,
                    number(p, "discount"), number(p, "stamp"), required(p, "notes"), lines);
        } catch (IllegalArgumentException | DateTimeException ex) {
            throw new IOException("Not a valid invoice file", ex);
        }
    }

    private static BigDecimal number(Properties p, String key) {
        return new BigDecimal(required(p, key));
    }

    private static String required(Properties p, String key) {
        String value = p.getProperty(key);
        if (value == null) {
            throw new IllegalArgumentException("Missing " + key);
        }
        return value;
    }
}
