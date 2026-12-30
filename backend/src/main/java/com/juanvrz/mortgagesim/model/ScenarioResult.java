package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * @param fundsRunOutYear first year in which the mortgage plan needs outside money, or null if never
 * @param differences     mortgage plan minus cash plan at each horizon
 */
public record ScenarioResult(
        Scenario scenario,
        BigDecimal investmentReturn,
        Integer fundsRunOutYear,
        List<Difference> differences
) {
    public enum Scenario { PESSIMISTIC, BASE, OPTIMISTIC, EARLY_CRASH }

    public record Difference(int years, BigDecimal amount) {}
}
