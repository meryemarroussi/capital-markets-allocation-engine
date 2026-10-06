package com.investment.capital_markets_allocation_engine.offering;

import com.investment.capital_markets_allocation_engine.investor.CreateInvestorRequest;
import com.investment.capital_markets_allocation_engine.investor.InvestorNotFoundException;
import com.investment.capital_markets_allocation_engine.investor.InvestorService;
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
class OfferingServiceTest {

    @Autowired private OfferingService offeringService;
    @Autowired private InvestorService investorService;

    private Instant opens() { return Instant.now(); }
    private Instant closes() { return Instant.now().plus(7, ChronoUnit.DAYS); }

    private UUID newInvestorId() {
        return investorService.createInvestor(
            new CreateInvestorRequest("Seller", UUID.randomUUID() + "@test.com", true)).id();
    }

    @Test
    void createsAnIpoOffering() {
        OfferingResponse response = offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.IPO, "Acme Corp", new BigDecimal("25.00"), 10000,
            opens(), closes(), null, null, null, null, null));

        assertThat(response.id()).isNotNull();
        assertThat(response.type()).isEqualTo("IPO");
        assertThat(response.status()).isEqualTo(OfferingStatus.OPEN);
    }

    @Test
    void rejectsClosingDateBeforeOpeningDate() {
        assertThrows(InvalidOfferingTermsException.class, () ->
            offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.IPO, "Acme Corp", new BigDecimal("25.00"), 10000,
                closes(), opens(), null, null, null, null, null)));
    }

    @Test
    void rejectsPrivatePlacementWithoutMinimumInvestment() {
        assertThrows(InvalidOfferingTermsException.class, () ->
            offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.PRIVATE_PLACEMENT, "Beta Inc", new BigDecimal("10.00"), 5000,
                opens(), closes(), null, true, null, null, null)));
    }

    @Test
    void rejectsPrivatePlacementWithMinimumAboveTotalRaise() {
        // total raise = 5000 x 10 = 50,000; minimum of 60,000 could never be met
        assertThrows(InvalidOfferingTermsException.class, () ->
            offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.PRIVATE_PLACEMENT, "Beta Inc", new BigDecimal("10.00"), 5000,
                opens(), closes(), new BigDecimal("60000"), true, null, null, null)));
    }

    @Test
    void createsAValidSecondaryOffering() {
        OfferingResponse response = offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.SECONDARY, "Gamma Ltd", new BigDecimal("10.00"), 1000,
            opens(), closes(), null, null,
            new BigDecimal("9.00"), new BigDecimal("11.00"), newInvestorId()));

        assertThat(response.type()).isEqualTo("SecondaryOffering");
    }

    @Test
    void rejectsSecondaryWithPriceOutsideBand() {
        UUID seller = newInvestorId();
        assertThrows(InvalidOfferingTermsException.class, () ->
            offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.SECONDARY, "Gamma Ltd", new BigDecimal("10.00"), 1000,
                opens(), closes(), null, null,
                new BigDecimal("12.00"), new BigDecimal("15.00"), seller)));
    }

    @Test
    void rejectsSecondaryWithUnknownSeller() {
        assertThrows(InvestorNotFoundException.class, () ->
            offeringService.createOffering(new CreateOfferingRequest(
                OfferingType.SECONDARY, "Gamma Ltd", new BigDecimal("10.00"), 1000,
                opens(), closes(), null, null,
                new BigDecimal("9.00"), new BigDecimal("11.00"), UUID.randomUUID())));
    }
}