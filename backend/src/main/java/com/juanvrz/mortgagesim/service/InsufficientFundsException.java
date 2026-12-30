package com.juanvrz.mortgagesim.service;

/** The inputs are valid one by one, but the savings cannot buy the house. */
public class InsufficientFundsException extends RuntimeException {

    public InsufficientFundsException(String message) {
        super(message);
    }
}
