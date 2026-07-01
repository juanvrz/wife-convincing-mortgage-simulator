package com.juanvrz.mortgagesim.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

public record SimulationRequest(
        @NotNull @DecimalMin("1000.0")                        BigDecimal housePrice,
        @NotNull @DecimalMin("0.0") @DecimalMax("0.15")       BigDecimal purchaseCostsRate,
        @NotNull @DecimalMin("0.0")                           BigDecimal initialSavings,
        @NotNull @DecimalMin("0.0")                           BigDecimal monthlyBudget,
        @NotNull @DecimalMin("0.0")                           BigDecimal monthlyRent,
        @NotNull @DecimalMin("0.0") @DecimalMax("0.20")       BigDecimal mortgageRate,
        @Min(1) @Max(40)                                      int mortgageYears,
        @NotNull @DecimalMin("-0.10") @DecimalMax("0.20")     BigDecimal investmentReturn,
        @NotNull @DecimalMin("-0.05") @DecimalMax("0.15")     BigDecimal propertyAppreciation,
        @NotNull @DecimalMin("0.05") @DecimalMax("1.0")       BigDecimal planBDownPaymentPct,
        @NotNull @DecimalMin("0.0")                           BigDecimal planCBufferAfterPurchase,
        @Min(1) @Max(50)                                      int simulationYears
) {}
