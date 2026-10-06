package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record OfferingResponse(
    UUID id,
    String type,
    String companyName,
    BigDecimal pricePerShare,
    int totalSupply,
    OfferingStatus status,
    Instant opensAt,
    Instant closesAt,
    Integer unallocatedShares
) {
    public static OfferingResponse from(Offering offering) {
        return new OfferingResponse(
            offering.getId(),
            offering.getClass().getSimpleName(),
            offering.getCompanyName(),
            offering.getPricePerShare(),
            offering.getTotalSupply(),
            offering.getStatus(),
            offering.getOpensAt(),
            offering.getClosesAt(),
            offering.getUnallocatedShares()
        );
    }
}
