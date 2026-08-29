package com.investment.capital_markets_allocation_engine.offering;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;

import static org.assertj.core.api.Assertions.assertThat;

@SpringBootTest
class OfferingServiceTest {

    @Autowired
    private OfferingService offeringService;

    @Test
    void createsAnIpoOffering() {
        CreateOfferingRequest request = new CreateOfferingRequest(
            OfferingType.IPO,
            "Acme Corp",
            new BigDecimal("25.00"),
            10000,
            Instant.now(),
            Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, null, null
        );

        OfferingResponse response = offeringService.createOffering(request);

        assertThat(response.id()).isNotNull();
        assertThat(response.type()).isEqualTo("IPO");
        assertThat(response.status()).isEqualTo(OfferingStatus.OPEN);
    }
}