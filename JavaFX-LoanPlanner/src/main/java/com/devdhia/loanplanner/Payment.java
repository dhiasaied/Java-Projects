package com.devdhia.loanplanner;

import java.math.BigDecimal;

/** One line of a repayment schedule. {@code period} is a month or a year number. */
public record Payment(int period, BigDecimal paid, BigDecimal interest, BigDecimal capital, BigDecimal balance) {
}
