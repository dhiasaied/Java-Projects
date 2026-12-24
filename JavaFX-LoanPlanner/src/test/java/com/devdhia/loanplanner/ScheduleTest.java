package com.devdhia.loanplanner;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;

import java.math.BigDecimal;
import org.junit.jupiter.api.Test;

class ScheduleTest {

    private static Loan loan(String principal, double rate, int months, String extra) {
        return new Loan(new BigDecimal(principal), rate, months, new BigDecimal(extra), 2);
    }

    @Test
    void matchesTheStandardAnnuityFormula() {
        Schedule schedule = Schedule.of(loan("100000", 6, 360, "0"));
        assertEquals(new BigDecimal("599.55"), schedule.instalment());
        assertEquals(360, schedule.months().size());
    }

    @Test
    void repaysExactlyTheCapital() {
        Schedule schedule = Schedule.of(loan("80000", 8.5, 180, "0"));
        BigDecimal capital = schedule.months().stream().map(Payment::capital).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, capital.compareTo(new BigDecimal("80000")));
        assertEquals(0, schedule.months().get(179).balance().signum());
        assertEquals(0, schedule.totalPaid().compareTo(capital.add(schedule.totalInterest())));
    }

    @Test
    void supportsInterestFreeLoans() {
        Schedule schedule = Schedule.of(loan("1000", 0, 3, "0"));
        assertEquals(new BigDecimal("333.33"), schedule.instalment());
        assertEquals(new BigDecimal("333.34"), schedule.months().get(2).paid());
        assertEquals(0, schedule.totalInterest().signum());
    }

    @Test
    void extraPaymentsShortenTheLoan() {
        Schedule normal = Schedule.of(loan("80000", 8.5, 180, "0"));
        Schedule faster = Schedule.of(loan("80000", 8.5, 180, "200"));
        assertTrue(faster.months().size() < normal.months().size());
        assertTrue(faster.totalInterest().compareTo(normal.totalInterest()) < 0);
        assertEquals(0, faster.months().get(faster.months().size() - 1).balance().signum());
    }

    @Test
    void yearsAddUpToTheMonths() {
        Schedule schedule = Schedule.of(loan("25000", 5, 30, "0"));
        assertEquals(3, schedule.years().size());
        BigDecimal paid = schedule.years().stream().map(Payment::paid).reduce(BigDecimal.ZERO, BigDecimal::add);
        assertEquals(0, paid.compareTo(schedule.totalPaid()));
    }

    @Test
    void exportsOneCsvLinePerMonth() {
        assertEquals(13, Schedule.of(loan("1200", 3, 12, "0")).toCsv().lines().count());
    }

    @Test
    void rejectsInvalidTerms() {
        assertThrows(IllegalArgumentException.class, () -> loan("0", 5, 12, "0"));
        assertThrows(IllegalArgumentException.class, () -> loan("100", -1, 12, "0"));
    }
}
