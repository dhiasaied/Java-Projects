package com.devdhia.invoicemaker;

import java.math.BigDecimal;

/** One invoiced item. The price excludes tax and the rate is a percentage. */
public record Line(String description, BigDecimal quantity, BigDecimal unitPrice, BigDecimal vatRate) {

    public Line {
        description = description == null ? "" : description.strip();
        if (quantity.signum() < 0 || unitPrice.signum() < 0 || vatRate.signum() < 0) {
            throw new IllegalArgumentException("Invoice amounts cannot be negative");
        }
    }
}
