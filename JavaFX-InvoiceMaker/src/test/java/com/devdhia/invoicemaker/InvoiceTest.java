package com.devdhia.invoicemaker;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.io.IOException;
import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

class InvoiceTest {

    private static BigDecimal n(String value) {
        return new BigDecimal(value);
    }

    private static Invoice invoice(String currency, String discount, String stamp, Line... lines) {
        return new Invoice("Seller\nStreet", "Client é", "INV/1", LocalDate.of(2026, 1, 2), LocalDate.of(2026, 2, 1),
                currency, n(discount), n(stamp), "a = b # c", List.of(lines));
    }

    @Test
    void addsVatPerRateAndStampDuty() {
        Totals totals = Totals.of(invoice("TND", "0", "1", new Line("A", n("2"), n("100"), n("19")),
                new Line("B", n("1"), n("50"), n("19.0")), new Line("C", n("4"), n("10"), n("7"))));
        assertEquals(n("290.000"), totals.subtotal());
        assertEquals(2, totals.vat().size());
        assertEquals(n("47.500"), totals.vat().get(n("19")));
        assertEquals(n("2.800"), totals.vat().get(n("7")));
        assertEquals(n("341.300"), totals.total());
    }

    @Test
    void discountReducesTheTaxBase() {
        Totals totals = Totals.of(invoice("EUR", "10", "0", new Line("A", n("1"), n("200"), n("20"))));
        assertEquals(n("20.00"), totals.discount());
        assertEquals(n("36.00"), totals.vat().get(n("2E+1")));
        assertEquals(n("216.00"), totals.total());
    }

    @Test
    void roundsToTheCurrency() {
        Line line = new Line("A", n("3"), n("0.3335"), n("0"));
        assertEquals(n("1.001"), Totals.of(invoice("TND", "0", "0", line)).total());
        assertEquals(n("1.00"), Totals.of(invoice("USD", "0", "0", line)).total());
    }

    @Test
    void emptyInvoicesAreWorthNothing() {
        assertEquals(n("0.00"), Totals.of(invoice("EUR", "0", "0")).total());
    }

    @Test
    void fileRoundTrip(@TempDir Path folder) throws IOException {
        Invoice original = invoice("TND", "5", "1.000", new Line("Tab\tand: colon", n("1.5"), n("10.250"), n("19")));
        Path file = folder.resolve("a.invoice");
        InvoiceFile.save(original, file);
        assertEquals(original, InvoiceFile.open(file));
    }

    @Test
    void rejectsInvalidFiles(@TempDir Path folder) throws IOException {
        Path file = folder.resolve("bad.invoice");
        Files.writeString(file, "lines=9999");
        assertThrows(IOException.class, () -> InvoiceFile.open(file));
        Files.writeString(file, "hello");
        assertThrows(IOException.class, () -> InvoiceFile.open(file));
    }

    @Test
    void refusesNegativeAmounts() {
        assertThrows(IllegalArgumentException.class, () -> new Line("A", n("-1"), n("1"), n("0")));
        assertTrue(Totals.decimals("TND") == 3 && Totals.decimals("EUR") == 2);
    }
}
