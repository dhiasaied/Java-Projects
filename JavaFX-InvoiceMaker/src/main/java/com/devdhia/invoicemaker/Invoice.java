package com.devdhia.invoicemaker;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

/** Full content of an invoice. {@code stampDuty} is a fixed amount added after tax. */
public record Invoice(String seller, String client, String number, LocalDate date, LocalDate due, String currency,
                      BigDecimal discountPercent, BigDecimal stampDuty, String notes, List<Line> lines) {

    /** More lines would not fit on a single A4 page. */
    public static final int MAX_LINES = 14;

    public Invoice {
        lines = List.copyOf(lines);
    }
}
