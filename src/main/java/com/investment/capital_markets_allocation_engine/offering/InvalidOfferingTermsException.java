package com.investment.capital_markets_allocation_engine.offering;

public class InvalidOfferingTermsException extends RuntimeException {
    public InvalidOfferingTermsException(String message) {
        super(message);
    }
}