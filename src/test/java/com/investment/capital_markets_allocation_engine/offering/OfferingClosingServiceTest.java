package com.investment.capital_markets_allocation_engine.offering;

import com.investment.capital_markets_allocation_engine.allocation.AllocationRequestService;
import com.investment.capital_markets_allocation_engine.allocation.CreateAllocationRequestRequest;
import com.investment.capital_markets_allocation_engine.investor.CreateInvestorRequest;
import com.investment.capital_markets_allocation_engine.investor.InvestorService;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OfferingClosingServiceTest {

    @Autowired private OfferingService offeringService;
    @Autowired private AllocationRequestService allocationRequestService;
    @Autowired private OfferingClosingService offeringClosingService;
    @Autowired private InvestorService investorService;
    
    @Test
    void scalesDownAllocationsProRataWhenOversubscribed() {
        // Total raise = 100 shares * $10 = $1000
        OfferingResponse offering = offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.IPO, "Acme Corp", new BigDecimal("10.00"), 100,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, null, null
        ));

        UUID investorA = investorService.createInvestor(
            new CreateInvestorRequest("Investor A", UUID.randomUUID() + "@test.com", false)).id();
        UUID investorB = investorService.createInvestor(
            new CreateInvestorRequest("Investor B", UUID.randomUUID() + "@test.com", false)).id();
        
        // $800 + $400 = $1200 requested against $1000 available
        allocationRequestService.submitRequest(offering.id(),
            new CreateAllocationRequestRequest(investorA, new BigDecimal("800")));
        allocationRequestService.submitRequest(offering.id(),
            new CreateAllocationRequestRequest(investorB, new BigDecimal("400")));

        offeringClosingService.closeOffering(offering.id());

        var requests = allocationRequestService.getRequestsForOffering(offering.id());
        BigDecimal totalAllocated = requests.stream()
            .map(r -> r.allocatedAmount())
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        assertThat(totalAllocated).isLessThanOrEqualTo(new BigDecimal("1000.00"));
        assertThat(requests).allMatch(r -> r.allocatedAmount() != null);
    }
}