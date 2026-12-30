package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * @param initialInvestment amount invested on day one, after buying and setting aside the instalment reserve
 * @param fundsRunOutYear   first year in which instalments need money from outside, or null if never
 * @param yearlySnapshots   year 0 (right after buying) to the last simulated year
 */
public record PlanResult(
        PlanId planId,
        BigDecimal initialInvestment,
        BigDecimal totalInterestPaid,
        BigDecimal finalNetWorth,
        Integer fundsRunOutYear,
        List<YearlySnapshot> yearlySnapshots
) {}
