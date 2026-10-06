package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;

import com.investment.capital_markets_allocation_engine.investor.Investor;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("PRIVATE_PLACEMENT")
@Getter
@Setter
@NoArgsConstructor
public class PrivatePlacement extends Offering {
    private BigDecimal minInvestment;
    private boolean accreditedInvestorsOnly;

    @Override
    public void validateTerms() {
        super.validateTerms();
        if (minInvestment == null || minInvestment.signum() <= 0) {
            throw new InvalidOfferingTermsException("A private placement needs a positive minimum investment");
        }
        if (minInvestment.compareTo(totalRaiseAmount()) > 0) {
            throw new InvalidOfferingTermsException("Minimum investment cannot exceed the total amount being raised");
        }
    }

    @Override
    public void validateRequest(Investor investor, BigDecimal requestedAmount) {
        super.validateRequest(investor, requestedAmount);
        if (accreditedInvestorsOnly && !investor.isAccredited()) {
            throw new InvestorNotEligibleException("This offering is restricted to accredited investors");
        }
        if (requestedAmount.compareTo(minInvestment) < 0) {
            throw new MinimumInvestmentNotMetException(minInvestment);
        }
    }
}
