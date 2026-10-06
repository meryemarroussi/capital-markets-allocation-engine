package com.investment.capital_markets_allocation_engine.investor;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;

public record CreateInvestorRequest(
    @NotBlank String name,
    @NotBlank @Email String email,
    boolean accredited
) {}