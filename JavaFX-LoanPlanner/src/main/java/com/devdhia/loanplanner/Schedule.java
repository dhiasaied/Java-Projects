package com.devdhia.loanplanner;

import java.math.BigDecimal;
import java.math.MathContext;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.List;

/** Amortization schedule with constant instalments, rounded to the currency on every line. */
public final class Schedule {

    private final BigDecimal instalment;
    private final List<Payment> months;

    private Schedule(BigDecimal instalment, List<Payment> months) {
        this.instalment = instalment;
        this.months = List.copyOf(months);
    }

    public static Schedule of(Loan loan) {
        BigDecimal rate = BigDecimal.valueOf(loan.annualRate()).divide(BigDecimal.valueOf(1200), MathContext.DECIMAL64);
        BigDecimal instalment = instalment(loan, rate);
        BigDecimal balance = loan.principal().setScale(loan.decimals(), RoundingMode.HALF_UP);
        List<Payment> lines = new ArrayList<>();
        for (int month = 1; month <= loan.months() && balance.signum() > 0; month++) {
            BigDecimal interest = balance.multiply(rate).setScale(loan.decimals(), RoundingMode.HALF_UP);
            BigDecimal capital = instalment.subtract(interest).add(loan.extraMonthly());
            // The last line absorbs the rounding differences.
            if (month == loan.months() || capital.compareTo(balance) > 0) {
                capital = balance;
            }
            balance = balance.subtract(capital);
            lines.add(new Payment(month, capital.add(interest), interest, capital, balance));
        }
        return new Schedule(instalment, lines);
    }

    private static BigDecimal instalment(Loan loan, BigDecimal rate) {
        if (rate.signum() == 0) {
            return loan.principal().divide(BigDecimal.valueOf(loan.months()), loan.decimals(), RoundingMode.HALF_UP);
        }
        BigDecimal growth = BigDecimal.ONE.add(rate).pow(loan.months(), MathContext.DECIMAL64);
        return loan.principal().multiply(rate).multiply(growth)
                .divide(growth.subtract(BigDecimal.ONE), loan.decimals(), RoundingMode.HALF_UP);
    }

    /** Regular monthly payment, without the optional extra amount. */
    public BigDecimal instalment() {
        return instalment;
    }

    public List<Payment> months() {
        return months;
    }

    public BigDecimal totalInterest() {
        return months.stream().map(Payment::interest).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    public BigDecimal totalPaid() {
        return months.stream().map(Payment::paid).reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    /** Groups the monthly lines by loan year. */
    public List<Payment> years() {
        List<Payment> years = new ArrayList<>();
        for (int start = 0; start < months.size(); start += 12) {
            List<Payment> part = months.subList(start, Math.min(start + 12, months.size()));
            BigDecimal interest = part.stream().map(Payment::interest).reduce(BigDecimal.ZERO, BigDecimal::add);
            BigDecimal capital = part.stream().map(Payment::capital).reduce(BigDecimal.ZERO, BigDecimal::add);
            years.add(new Payment(start / 12 + 1, interest.add(capital), interest, capital,
                    part.get(part.size() - 1).balance()));
        }
        return years;
    }

    public String toCsv() {
        StringBuilder csv = new StringBuilder("month,payment,interest,capital,balance\n");
        for (Payment p : months) {
            csv.append(p.period()).append(',').append(p.paid().toPlainString()).append(',')
                    .append(p.interest().toPlainString()).append(',').append(p.capital().toPlainString()).append(',')
                    .append(p.balance().toPlainString()).append('\n');
        }
        return csv.toString();
    }
}
