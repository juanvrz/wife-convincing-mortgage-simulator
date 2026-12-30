package com.juanvrz.mortgagesim.model;

import java.math.BigDecimal;
import java.util.List;

public record SimulationResult(
        BigDecimal monthlyPayment,
        BigDecimal loanAmount,
        List<PlanResult> plans,
        List<HorizonComparison> horizons,
        List<ScenarioResult> scenarios
) {}
