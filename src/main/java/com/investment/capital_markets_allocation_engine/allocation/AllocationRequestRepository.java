package com.investment.capital_markets_allocation_engine.allocation;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;
import java.util.UUID;

public interface AllocationRequestRepository extends JpaRepository<AllocationRequest, UUID> {
    List<AllocationRequest> findByOfferingId(UUID offeringId);
    List<AllocationRequest> findByInvestorId(UUID investorId);
}