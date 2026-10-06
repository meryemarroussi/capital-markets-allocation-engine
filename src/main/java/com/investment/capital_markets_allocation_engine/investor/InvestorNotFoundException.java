package com.investment.capital_markets_allocation_engine.investor;

import java.util.UUID;

public class InvestorNotFoundException extends RuntimeException {
    public InvestorNotFoundException(UUID id) {
        super("Investor not found: " + id);
    }
}