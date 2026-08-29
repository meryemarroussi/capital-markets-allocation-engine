package com.investment.capital_markets_allocation_engine.offering;

import java.util.List;
import java.util.UUID;

import org.springframework.data.jpa.repository.JpaRepository;

public interface OfferingRepository extends JpaRepository<Offering, UUID> {
    List<Offering> findByStatus(OfferingStatus status);
}
