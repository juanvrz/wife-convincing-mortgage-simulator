package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;

/**
 * Both plans compared after a number of years.
 *
 * @param difference      mortgage plan minus cash plan; positive means the mortgage plan is ahead
 * @param differenceToday the same difference in today's money
 * @param winner          plan with the higher net worth, or null when they are within one euro
 * @param breakEvenReturn annual investment return at which both plans tie, or null if there is none
 *                        between -10% and 30%
 */
public record HorizonComparison(
        Term term,
        int years,
        BigDecimal cashNetWorth,
        BigDecimal mortgageNetWorth,
        BigDecimal difference,
        BigDecimal differenceToday,
        PlanId winner,
        BigDecimal breakEvenReturn
) {
    public enum Term {
        SHORT(5), MEDIUM(15), LONG(30);

        private final int years;

        Term(int years) {
            this.years = years;
        }

        public int years() {
            return years;
        }
    }
}
