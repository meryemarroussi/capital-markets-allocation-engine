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

    @Autowired private OfferingService offeringService;
    @Autowired private InvestorService investorService;
    @Autowired private AllocationRequestService allocationRequestService;

    private UUID newInvestor(boolean accredited) {
        return investorService.createInvestor(
            new CreateInvestorRequest("Test Investor", UUID.randomUUID() + "@test.com", accredited)).id();
    }

    private OfferingResponse newIpo() {
        return offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.IPO, "Acme Corp", new BigDecimal("25.00"), 10000,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, null, null, null));
    }

    private OfferingResponse newPrivatePlacement(boolean accreditedOnly) {
        return offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.PRIVATE_PLACEMENT, "Beta Inc", new BigDecimal("10.00"), 5000,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            new BigDecimal("10000"), accreditedOnly, null, null, null));
    }

    private AllocationRequestResponse submit(UUID offeringId, UUID investorId, String amount) {
        return allocationRequestService.submitRequest(offeringId,
            new CreateAllocationRequestRequest(investorId, new BigDecimal(amount)));
    }

    @Test
    void submitsAnAllocationRequestForAnOpenOffering() {
        AllocationRequestResponse response = submit(newIpo().id(), newInvestor(false), "5000");

        assertThat(response.id()).isNotNull();
        assertThat(response.allocatedAmount()).isNull();
        assertThat(response.allocatedShares()).isNull();
    }

    @Test
    void rejectsRequestsFromUnknownInvestors() {
        UUID offeringId = newIpo().id();
        assertThrows(InvestorNotFoundException.class, () -> submit(offeringId, UUID.randomUUID(), "5000"));
    }

    @Test
    void rejectsRequestsSmallerThanOneShare() {
        UUID offeringId = newIpo().id();          // price is 25.00 per share
        UUID investorId = newInvestor(false);
        assertThrows(MinimumInvestmentNotMetException.class, () -> submit(offeringId, investorId, "10"));
    }

    @Test
    void rejectsRequestsBelowPrivatePlacementMinimum() {
        UUID offeringId = newPrivatePlacement(false).id();
        UUID investorId = newInvestor(true);
        assertThrows(MinimumInvestmentNotMetException.class, () -> submit(offeringId, investorId, "500"));
    }

    @Test
    void rejectsNonAccreditedInvestorOnAccreditedOnlyPlacement() {
        UUID offeringId = newPrivatePlacement(true).id();
        UUID investorId = newInvestor(false);
        assertThrows(InvestorNotEligibleException.class, () -> submit(offeringId, investorId, "15000"));
    }

    @Test
    void acceptsAccreditedInvestorOnAccreditedOnlyPlacement() {
        AllocationRequestResponse response = submit(newPrivatePlacement(true).id(), newInvestor(true), "15000");
        assertThat(response.id()).isNotNull();
    }

    @Test
    void sellerCannotBuyTheirOwnSecondaryShares() {
        UUID sellerId = newInvestor(true);
        OfferingResponse offering = offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.SECONDARY, "Gamma Ltd", new BigDecimal("10.00"), 1000,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, new BigDecimal("9.00"), new BigDecimal("11.00"), sellerId));

        assertThrows(InvestorNotEligibleException.class, () -> submit(offering.id(), sellerId, "500"));
        assertThat(submit(offering.id(), newInvestor(false), "500").id()).isNotNull();
    }
}
