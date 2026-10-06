package com.investment.capital_markets_allocation_engine.allocation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

public record AllocationRequestResponse(
    UUID id,
    UUID offeringId,
    UUID investorId,
    BigDecimal requestedAmount,
    BigDecimal allocatedAmount,
    Integer allocatedShares,
    Instant submittedAt
) {
    public static AllocationRequestResponse from(AllocationRequest request) {
        return new AllocationRequestResponse(
            request.getId(),
            request.getOfferingId(),
            request.getInvestorId(),
            request.getRequestedAmount(),
            request.getAllocatedAmount(),
            request.getAllocatedShares(),
            request.getSubmittedAt()
        );
    }
}
