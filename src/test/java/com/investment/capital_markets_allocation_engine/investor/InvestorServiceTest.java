package com.investment.capital_markets_allocation_engine.investor;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
class InvestorServiceTest {

    @Autowired private InvestorService investorService;

    @Test
    void createsAndFetchesAnInvestor() {
        String email = UUID.randomUUID() + "@test.com";
        InvestorResponse created = investorService.createInvestor(
            new CreateInvestorRequest("Jane Doe", email, true));

        InvestorResponse fetched = investorService.getInvestor(created.id());

        assertThat(fetched.email()).isEqualTo(email);
        assertThat(fetched.accredited()).isTrue();
    }

    @Test
    void rejectsDuplicateEmails() {
        String email = UUID.randomUUID() + "@test.com";
        investorService.createInvestor(new CreateInvestorRequest("First", email, false));

        assertThrows(DuplicateEmailException.class, () ->
            investorService.createInvestor(new CreateInvestorRequest("Second", email, false)));
    }
}