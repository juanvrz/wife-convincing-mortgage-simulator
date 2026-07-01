package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;
import java.util.List;

public record PlanResult(
        PlanId planId,
        int purchaseYear,
        BigDecimal totalInterestPaid,
        BigDecimal totalRentPaid,
        BigDecimal finalNetWorth,
        List<YearlySnapshot> yearlySnapshots
) {}
