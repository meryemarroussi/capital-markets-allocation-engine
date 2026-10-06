package com.investment.capital_markets_allocation_engine.offering;

public class InvestorNotEligibleException extends RuntimeException {
    public InvestorNotEligibleException(String message) {
        super(message);
    }
}