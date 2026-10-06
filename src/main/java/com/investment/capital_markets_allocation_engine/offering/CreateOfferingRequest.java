package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

public record CreateOfferingRequest(
    @NotNull OfferingType type,
    @NotBlank String companyName,
    @NotNull @Positive BigDecimal pricePerShare,
    @Positive int totalSupply,
    @NotNull Instant opensAt,
    @NotNull Instant closesAt,
    BigDecimal minInvestment, // private placement specific
    Boolean accreditedInvestorsOnly, // private placement specific
    BigDecimal minPrice, // secondary offering specific
    BigDecimal maxPrice, // secondary offering specific
    UUID sellingInvestorId // secondary offering specific
) {}
