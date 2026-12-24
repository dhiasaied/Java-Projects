package com.devdhia.loanplanner;

import java.math.BigDecimal;

/**
 * Loan terms entered by the user.
 *
 * @param principal    amount borrowed
 * @param annualRate   nominal yearly rate in percent, for example 8.5
 * @param months       planned duration
 * @param extraMonthly additional capital repaid every month
 * @param decimals     number of decimals of the currency (3 for the dinar, 2 for the euro)
 */
public record Loan(BigDecimal principal, double annualRate, int months, BigDecimal extraMonthly, int decimals) {

    public Loan {
        if (principal.signum() <= 0 || months <= 0 || annualRate < 0 || extraMonthly.signum() < 0) {
            throw new IllegalArgumentException("Loan terms must be positive");
        }
    }
}
