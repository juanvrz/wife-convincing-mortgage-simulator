package com.juanvrz.mortgagesim.model;

public enum PlanId {
    CASH_PURCHASE("Pay for the house in cash"),
    MORTGAGE_AND_INVEST("Pay a down payment and invest the rest");

    private final String displayName;

    PlanId(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
