package com.juanvrz.mortgagesim.service;

/** The inputs are valid one by one, but the money does not stretch far enough. */
public class InsufficientFundsException extends RuntimeException {

    public enum Reason { CANNOT_BUY_IN_CASH, CANNOT_PAY_INSTALMENTS }

    private final Reason reason;

    public InsufficientFundsException(Reason reason, String message) {
        super(message);
        this.reason = reason;
    }

    public Reason getReason() {
        return reason;
    }
}
