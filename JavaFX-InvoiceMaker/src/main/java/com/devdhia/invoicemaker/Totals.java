package com.devdhia.invoicemaker;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Currency;
import java.util.Map;
import java.util.TreeMap;

/** Amounts calculated from an invoice, rounded to the decimals of its currency. */
public record Totals(BigDecimal subtotal, BigDecimal discount, Map<BigDecimal, BigDecimal> vat, BigDecimal stampDuty,
                     BigDecimal total) {

    private static final BigDecimal HUNDRED = BigDecimal.valueOf(100);

    /** The discount applies to every line in proportion, and VAT is calculated once per rate. */
    public static Totals of(Invoice invoice) {
        int decimals = decimals(invoice.currency());
        BigDecimal kept = HUNDRED.subtract(invoice.discountPercent());
        BigDecimal subtotal = BigDecimal.ZERO;
        Map<BigDecimal, BigDecimal> bases = new TreeMap<>();
        for (Line line : invoice.lines()) {
            BigDecimal amount = amount(line, decimals);
            subtotal = subtotal.add(amount);
            if (line.vatRate().signum() > 0) {
                bases.merge(line.vatRate().stripTrailingZeros(), amount, BigDecimal::add);
            }
        }
        BigDecimal discount = round(subtotal.multiply(invoice.discountPercent()).divide(HUNDRED), decimals);
        Map<BigDecimal, BigDecimal> vat = new TreeMap<>();
        BigDecimal total = subtotal.subtract(discount).add(invoice.stampDuty());
        for (Map.Entry<BigDecimal, BigDecimal> base : bases.entrySet()) {
            BigDecimal tax = round(base.getValue().multiply(kept).multiply(base.getKey())
                    .divide(BigDecimal.valueOf(10_000)), decimals);
            vat.put(base.getKey(), tax);
            total = total.add(tax);
        }
        return new Totals(round(subtotal, decimals), discount, vat, round(invoice.stampDuty(), decimals),
                round(total, decimals));
    }

    public static BigDecimal amount(Line line, int decimals) {
        return round(line.quantity().multiply(line.unitPrice()), decimals);
    }

    public static int decimals(String currency) {
        return Currency.getInstance(currency).getDefaultFractionDigits();
    }

    private static BigDecimal round(BigDecimal value, int decimals) {
        return value.setScale(decimals, RoundingMode.HALF_UP);
    }
}
