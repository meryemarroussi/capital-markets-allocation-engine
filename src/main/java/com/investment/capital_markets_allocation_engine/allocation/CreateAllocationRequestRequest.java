package com.investment.capital_markets_allocation_engine.allocation;

import java.math.BigDecimal;
import java.util.UUID;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateAllocationRequestRequest(
    @NotNull UUID investorId,
    @NotNull @Positive BigDecimal requestedAmount
) {}
