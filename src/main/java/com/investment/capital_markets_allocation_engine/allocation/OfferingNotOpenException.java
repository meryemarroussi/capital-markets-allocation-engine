package com.investment.capital_markets_allocation_engine.allocation;

import java.util.UUID;

public class OfferingNotOpenException extends RuntimeException {
    public OfferingNotOpenException(UUID offeringId) {
        super("Offering is not open for allocation requests: " + offeringId);
    }
}
