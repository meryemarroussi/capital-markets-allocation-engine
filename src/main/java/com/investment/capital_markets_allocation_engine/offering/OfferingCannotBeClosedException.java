package com.investment.capital_markets_allocation_engine.offering;

import java.util.UUID;

public class OfferingCannotBeClosedException extends RuntimeException {
    public OfferingCannotBeClosedException(UUID offeringId) {
        super("Offering cannot be closed because it is not open: " + offeringId);
    }
}
