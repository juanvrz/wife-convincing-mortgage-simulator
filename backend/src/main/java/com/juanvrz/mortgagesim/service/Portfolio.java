package com.juanvrz.mortgagesim.service;

/** Accumulating fund: gains are taxed only when sold, in proportion to the amount sold. */
final class Portfolio {

    private double value;
    private double costBasis;
    private double realisedThisYear;

    double value() {
        return value;
    }

    void startYear() {
        realisedThisYear = 0;
    }

    void grow(double rate) {
        value *= 1 + rate;
    }

    void buy(double amount) {
        value += amount;
        costBasis += amount;
    }

    double latentTax() {
        return SavingsTax.onExtra(value - costBasis, realisedThisYear);
    }

    double valueAfterTax() {
        return value - latentTax();
    }

    /** Sells enough to obtain {@code net} after tax, or everything if it is not enough. Returns what it obtained. */
    double sellForNet(double net) {
        double obtained = Math.min(net, valueAfterTax());
        double gainShare = value > 0 ? 1 - costBasis / value : 0;
        double gross = net >= valueAfterTax() ? value
                : Math.min(value, SavingsTax.grossSaleFor(net, gainShare, realisedThisYear));
        realisedThisYear += Math.max(0, gross * gainShare);
        costBasis *= value > 0 ? 1 - gross / value : 0;
        value -= gross;
        return obtained;
    }
}
