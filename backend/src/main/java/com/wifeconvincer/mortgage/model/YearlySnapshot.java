package com.wifeconvincer.mortgage.model;

public record YearlySnapshot(
        int year,
        double portfolio,
        double mortgageBalance,
        double houseEquity,
        double netWorth,
        boolean ownsHouse
) {}
