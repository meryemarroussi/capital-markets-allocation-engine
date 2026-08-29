package com.investment.capital_markets_allocation_engine.offering;

import java.util.UUID;

public class OfferingNotFoundException extends RuntimeException {
    public OfferingNotFoundException(UUID id) {
        super("Offering not found with id: " + id);
    }
}
