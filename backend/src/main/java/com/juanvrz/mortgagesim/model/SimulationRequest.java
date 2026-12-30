package com.juanvrz.mortgagesim.model;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import java.math.BigDecimal;

/**
 * Inputs shared by both plans. Rates are fractions: 0.03 means 3%.
 *
 * @param initialSavings   money available on day one, identical in both plans
 * @param monthlyBudget    money available every month, identical in both plans
 * @param mortgageRate     fixed nominal annual rate (TIN)
 * @param investmentReturn effective annual return, net of fund fees and before tax
 * @param cashBuffer       cash kept uninvested to cover instalments and surprises
 */
public record SimulationRequest(
        @NotNull @DecimalMin("1000") @DecimalMax("100000000") BigDecimal housePrice,
        @NotNull @DecimalMin("0.0") @DecimalMax("0.20")       BigDecimal purchaseCostsRate,
        @NotNull @DecimalMin("0.0") @DecimalMax("1000000000") BigDecimal initialSavings,
        @NotNull @DecimalMin("0.0") @DecimalMax("1000000")    BigDecimal monthlyBudget,
        @NotNull @DecimalMin("0.05") @DecimalMax("0.95")      BigDecimal downPaymentRate,
        @NotNull @DecimalMin("0.0") @DecimalMax("0.20")       BigDecimal mortgageRate,
        @Min(1) @Max(40)                                      int mortgageYears,
        @NotNull @DecimalMin("-0.10") @DecimalMax("0.20")     BigDecimal investmentReturn,
        @NotNull @DecimalMin("-0.05") @DecimalMax("0.15")     BigDecimal propertyAppreciation,
        @NotNull @DecimalMin("0.0") @DecimalMax("0.20")       BigDecimal inflation,
        @NotNull @DecimalMin("0.0") @DecimalMax("1000000000") BigDecimal cashBuffer,
        @Min(5) @Max(40)                                      int simulationYears
) {}
