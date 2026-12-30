package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;

/**
 * State of one plan at the end of a year.
 *
 * @param investments market value of the portfolio, before tax
 * @param latentTax   tax due if the whole portfolio were sold now
 * @param netWorth    propertyValue - mortgageDebt + cash + investments - latentTax
 */
public record YearlySnapshot(
        int year,
        BigDecimal propertyValue,
        BigDecimal mortgageDebt,
        BigDecimal investments,
        BigDecimal cash,
        BigDecimal latentTax,
        BigDecimal interestPaidThisYear,
        BigDecimal netWorth
) {}
