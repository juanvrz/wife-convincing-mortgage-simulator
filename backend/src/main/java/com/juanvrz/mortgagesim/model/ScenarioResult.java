package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;
import java.util.List;

/**
 * @param affordable  false when the money runs out before the simulation ends
 * @param differences mortgage plan minus cash plan at each horizon; empty when not affordable
 */
public record ScenarioResult(
        Scenario scenario,
        BigDecimal investmentReturn,
        boolean affordable,
        List<Difference> differences
) {
    public enum Scenario { PESSIMISTIC, BASE, OPTIMISTIC, EARLY_CRASH }

    public record Difference(int years, BigDecimal amount) {}
}
