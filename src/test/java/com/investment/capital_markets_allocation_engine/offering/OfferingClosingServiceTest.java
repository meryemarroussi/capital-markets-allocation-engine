package com.investment.capital_markets_allocation_engine.offering;

import com.investment.capital_markets_allocation_engine.allocation.AllocationRequestResponse;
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
import java.util.List;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OfferingClosingServiceTest {

    @Autowired private OfferingService offeringService;
    @Autowired private InvestorService investorService;
    @Autowired private AllocationRequestService allocationRequestService;
    @Autowired private OfferingClosingService offeringClosingService;

    // 100 shares at $10 = $1,000 total raise
    private OfferingResponse newSmallIpo() {
        return offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.IPO, "Acme Corp", new BigDecimal("10.00"), 100,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, null, null, null));
    }

    private UUID newInvestor() {
        return investorService.createInvestor(
            new CreateInvestorRequest("Investor", UUID.randomUUID() + "@test.com", false)).id();
    }

    private void submit(UUID offeringId, UUID investorId, String amount) {
        allocationRequestService.submitRequest(offeringId,
            new CreateAllocationRequestRequest(investorId, new BigDecimal(amount)));
    }

    private AllocationRequestResponse forInvestor(List<AllocationRequestResponse> list, UUID investorId) {
        return list.stream().filter(r -> r.investorId().equals(investorId)).findFirst().orElseThrow();
    }

    @Test
    void scalesDownToWholeSharesWhenOversubscribed() {
        OfferingResponse offering = newSmallIpo();
        UUID a = newInvestor();
        UUID b = newInvestor();
        submit(offering.id(), a, "800");   // wants 80 shares
        submit(offering.id(), b, "400");   // wants 40 shares -> 120 demanded vs 100 available

        OfferingResponse closed = offeringClosingService.closeOffering(offering.id());

        var requests = allocationRequestService.getRequestsForOffering(offering.id());
        AllocationRequestResponse ra = forInvestor(requests, a);
        AllocationRequestResponse rb = forInvestor(requests, b);

        assertThat(ra.allocatedShares()).isEqualTo(66);                  // 66.67 rounded down
        assertThat(ra.allocatedAmount()).isEqualByComparingTo("660");
        assertThat(rb.allocatedShares()).isEqualTo(33);                  // 33.33 rounded down
        assertThat(rb.allocatedAmount()).isEqualByComparingTo("330");
        assertThat(closed.unallocatedShares()).isEqualTo(1);             // 100 - 66 - 33
        assertThat(closed.status()).isEqualTo(OfferingStatus.ALLOCATED);
    }

    @Test
    void givesEveryoneWholeSharesWhenNotOversubscribed() {
        OfferingResponse offering = newSmallIpo();
        UUID a = newInvestor();
        submit(offering.id(), a, "505");   // $505 buys 50 whole shares at $10

        OfferingResponse closed = offeringClosingService.closeOffering(offering.id());

        AllocationRequestResponse ra = forInvestor(
            allocationRequestService.getRequestsForOffering(offering.id()), a);
        assertThat(ra.allocatedShares()).isEqualTo(50);
        assertThat(ra.allocatedAmount()).isEqualByComparingTo("500");
        assertThat(closed.unallocatedShares()).isEqualTo(50);
    }

    @Test
    void closingAnOfferingWithNoRequestsLeavesAllSharesUnallocated() {
        OfferingResponse closed = offeringClosingService.closeOffering(newSmallIpo().id());
        assertThat(closed.unallocatedShares()).isEqualTo(100);
    }
}