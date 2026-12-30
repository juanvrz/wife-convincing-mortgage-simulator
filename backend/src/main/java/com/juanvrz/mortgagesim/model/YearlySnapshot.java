package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;

/**
 * State of one plan at the end of a year.
 *
 * @param investments market value of the portfolio, before tax
 * @param latentTax   tax due if the whole portfolio were sold now
 * @param cash        what is left of the instalment reserve
 * @param outsideMoney what the instalments paid with money from outside would be worth, after tax,
 *                    had that money been invested instead; zero while the savings last
 * @param netWorth    propertyValue - mortgageDebt + cash + investments - latentTax - outsideMoney
 */
public record YearlySnapshot(
        int year,
        BigDecimal propertyValue,
        BigDecimal mortgageDebt,
        BigDecimal investments,
        BigDecimal cash,
        BigDecimal latentTax,
        BigDecimal outsideMoney,
        BigDecimal interestPaidThisYear,
        BigDecimal netWorth
) {}
