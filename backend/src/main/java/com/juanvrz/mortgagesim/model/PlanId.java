package com.juanvrz.mortgagesim.model;

public enum PlanId {
    EARLY_MORTGAGE("Buy early with small down payment"),
    LATE_MORTGAGE("Save longer, buy with large down payment"),
    CASH_PURCHASE("Save until buying outright");

    private final String displayName;

    PlanId(String displayName) {
        this.displayName = displayName;
    }

    public String getDisplayName() {
        return displayName;
    }
}
