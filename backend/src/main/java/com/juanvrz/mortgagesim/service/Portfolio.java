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

    /** Sells enough to obtain {@code net} after tax. Returns false, unchanged, if it cannot. */
    boolean sellForNet(double net) {
        if (net > value - latentTax() + 1e-6) {
            return false;
        }
        double gainShare = value > 0 ? 1 - costBasis / value : 0;
        double gross = Math.min(value, SavingsTax.grossSaleFor(net, gainShare, realisedThisYear));
        realisedThisYear += Math.max(0, gross * gainShare);
        costBasis *= value > 0 ? 1 - gross / value : 0;
        value -= gross;
        return true;
    }
}
