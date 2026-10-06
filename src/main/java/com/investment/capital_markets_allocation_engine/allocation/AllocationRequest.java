package com.investment.capital_markets_allocation_engine.allocation;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Getter
@Setter
@NoArgsConstructor
public class AllocationRequest {
    @Id
    @GeneratedValue
    private UUID id;

    @Column(nullable = false)
    private UUID offeringId;

    @Column(nullable = false)
    private UUID investorId;

    @Column(nullable = false)
    private BigDecimal requestedAmount;

    private BigDecimal allocatedAmount;
    private Integer allocatedShares;

    @Column(nullable = false)
    private Instant submittedAt = Instant.now();
}
