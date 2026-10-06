package com.investment.capital_markets_allocation_engine.allocation;

import com.investment.capital_markets_allocation_engine.investor.*;
import com.investment.capital_markets_allocation_engine.offering.*;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class AllocationRequestServiceTest {

    @Autowired
    private OfferingService offeringService;
    @Autowired
    private InvestorService investorService;
    @Autowired
    private AllocationRequestService allocationRequestService;

    private InvestorResponse newInvestor() {
        return investorService.createInvestor(
                new CreateInvestorRequest("Test Investor", UUID.randomUUID() + "@test.com", true));
    }

    @Test
    void submitsAnAllocationRequestForAnOpenOffering() {
        OfferingResponse offering = offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.IPO, "Acme Corp", new BigDecimal("25.00"), 10000,
                Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
                null, null, null, null));

        AllocationRequestResponse response = allocationRequestService.submitRequest(
                offering.id(),
                new CreateAllocationRequestRequest(newInvestor().id(), new BigDecimal("5000")));

        assertThat(response.id()).isNotNull();
        assertThat(response.allocatedAmount()).isNull();
    }

    @Test
    void rejectsRequestsBelowMinimumInvestmentForPrivatePlacement() {
        OfferingResponse offering = offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.PRIVATE_PLACEMENT, "Beta Inc", new BigDecimal("10.00"), 5000,
                Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
                new BigDecimal("10000"), true, null, null));
        UUID investorId = newInvestor().id();

        assertThrows(MinimumInvestmentNotMetException.class, () -> allocationRequestService.submitRequest(
                offering.id(),
                new CreateAllocationRequestRequest(investorId, new BigDecimal("500"))));
    }

    @Test
    void rejectsRequestsFromUnknownInvestors() {
        OfferingResponse offering = offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.IPO, "Acme Corp", new BigDecimal("25.00"), 10000,
                Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
                null, null, null, null));

        assertThrows(InvestorNotFoundException.class, () -> allocationRequestService.submitRequest(
                offering.id(),
                new CreateAllocationRequestRequest(UUID.randomUUID(), new BigDecimal("5000"))));
    }
}