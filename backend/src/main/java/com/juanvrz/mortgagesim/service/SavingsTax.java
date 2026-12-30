package com.juanvrz.mortgagesim.service;

/** Spanish personal income tax on savings income (IRPF, base del ahorro), 2026 scale. */
final class SavingsTax {

    private static final double[] UPPER_LIMITS = {6_000, 50_000, 200_000, 300_000, Double.POSITIVE_INFINITY};
    private static final double[] RATES = {0.19, 0.21, 0.23, 0.27, 0.30};

    private SavingsTax() {}

    static double on(double gain) {
        double tax = 0;
        double lower = 0;
        for (int i = 0; i < RATES.length && gain > lower; i++) {
            tax += (Math.min(gain, UPPER_LIMITS[i]) - lower) * RATES[i];
            lower = UPPER_LIMITS[i];
        }
        return tax;
    }

    /** Extra tax caused by a gain when others were already realised in the same year. */
    static double onExtra(double gain, double alreadyRealised) {
        return gain <= 0 ? 0 : on(alreadyRealised + gain) - on(alreadyRealised);
    }

    /**
     * Amount to sell so that, once taxed, {@code net} remains.
     *
     * @param gainShare fraction of every euro sold that is taxable gain
     */
    static double grossSaleFor(double net, double gainShare, double alreadyRealised) {
        if (gainShare <= 0) {
            return net;
        }
        double gross = 0;
        double realised = alreadyRealised;
        for (int i = 0; i < RATES.length; i++) {
            if (realised >= UPPER_LIMITS[i]) {
                continue;
            }
            double netPerEuro = 1 - gainShare * RATES[i];
            double bracketGross = (UPPER_LIMITS[i] - realised) / gainShare;
            if (net <= bracketGross * netPerEuro) {
                return gross + net / netPerEuro;
            }
            gross += bracketGross;
            net -= bracketGross * netPerEuro;
            realised = UPPER_LIMITS[i];
        }
        throw new IllegalStateException("The last tax bracket is unbounded");
    }
}
