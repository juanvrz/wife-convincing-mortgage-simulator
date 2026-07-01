package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;

public record YearlySnapshot(
        int year,
        BigDecimal propertyValue,
        BigDecimal mortgageDebt,
        BigDecimal investments,
        BigDecimal cash,
        BigDecimal rentPaidThisYear,
        BigDecimal interestPaidThisYear,
        BigDecimal netWorth
) {

    /**
     * Returns a snapshot for the given year with all monetary fields at zero.
     */
    public static YearlySnapshot empty(int year) {
        return new YearlySnapshot(year, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO, BigDecimal.ZERO,
                BigDecimal.ZERO, BigDecimal.ZERO);
    }
}
