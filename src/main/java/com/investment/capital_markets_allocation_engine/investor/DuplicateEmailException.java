package com.investment.capital_markets_allocation_engine.investor;

public class DuplicateEmailException extends RuntimeException {
    public DuplicateEmailException(String email) {
        super("An investor with this email already exists: " + email);
    }
}