package com.juanvrz.mortgagesim.service;

/** Fixed-rate loan with constant instalments (French amortisation). */
final class Mortgage {

    private final double monthlyRate;
    private final double payment;
    private double debt;
    private int monthsLeft;

    Mortgage(double principal, double annualRate, int years) {
        monthlyRate = annualRate / 12;
        monthsLeft = years * 12;
        debt = principal;
        payment = monthlyRate == 0
                ? principal / monthsLeft
                : principal * monthlyRate / (1 - Math.pow(1 + monthlyRate, -monthsLeft));
    }

    double payment() {
        return payment;
    }

    /** Instalment due this month: zero once the loan is repaid. */
    double paymentDue() {
        return monthsLeft > 0 ? payment : 0;
    }

    boolean isRepaid() {
        return monthsLeft == 0;
    }

    double debt() {
        return debt;
    }

    /** Pays one instalment and returns the interest it contained. */
    double payInstalment() {
        if (monthsLeft == 0) {
            return 0;
        }
        double interest = debt * monthlyRate;
        monthsLeft--;
        debt = monthsLeft == 0 ? 0 : debt - (payment - interest);
        return interest;
    }
}
