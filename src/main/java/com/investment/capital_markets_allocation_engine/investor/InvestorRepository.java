package com.investment.capital_markets_allocation_engine.investor;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.UUID;

public interface InvestorRepository extends JpaRepository<Investor, UUID> {
    boolean existsByEmail(String email);
}