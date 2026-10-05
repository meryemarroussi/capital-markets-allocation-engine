package com.investment.capital_markets_allocation_engine.allocation;

import java.math.BigDecimal;

public class MinimumInvestmentNotMetException extends RuntimeException {
    public MinimumInvestmentNotMetException(BigDecimal minimum) {
        super("Requested amount is below the minimum investment of " + minimum);
    }
}
