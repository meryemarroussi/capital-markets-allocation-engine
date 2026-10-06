package com.investment.capital_markets_allocation_engine.investor;

import java.time.Instant;
import java.util.UUID;

public record InvestorResponse(
    UUID id,
    String name,
    String email,
    boolean accredited,
    Instant createdAt
) {
    public static InvestorResponse from(Investor investor) {
        return new InvestorResponse(
            investor.getId(),
            investor.getName(),
            investor.getEmail(),
            investor.isAccredited(),
            investor.getCreatedAt()
        );
    }
}