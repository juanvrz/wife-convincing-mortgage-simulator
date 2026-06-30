package com.wifeconvincer.mortgage.model;

import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record SimulationRequest(
        @NotNull @DecimalMin("1000.0") Double housePrice,
        @NotNull @DecimalMin("0.0")    Double initialSavings,
        @NotNull @DecimalMin("0.0")    Double monthlyBudget,
        @NotNull @DecimalMin("0.0")    Double monthlyRent,
        @NotNull @DecimalMin("0.0")    Double mortgageRate,
        @NotNull @Min(1)               Integer mortgageYears,
        @NotNull @DecimalMin("0.0")    Double investmentReturn,
        @NotNull @DecimalMin("0.0")    Double planBDownPaymentPct,
        @NotNull @DecimalMin("0.0")    Double planCBufferAfterPurchase,
        @NotNull @Min(1)               Integer simulationYears
) {
    public SimulationRequest {
        if (planBDownPaymentPct > 1.0) {
            throw new IllegalArgumentException("planBDownPaymentPct must be <= 1.0");
        }
    }
}
