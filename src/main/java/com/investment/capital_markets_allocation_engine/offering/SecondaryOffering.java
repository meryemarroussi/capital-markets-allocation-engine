package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.util.UUID;

import com.investment.capital_markets_allocation_engine.investor.Investor;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("SECONDARY")
@Getter
@Setter
@NoArgsConstructor
public class SecondaryOffering extends Offering {
    private UUID sellingInvestorId;
    private BigDecimal minPrice;
    private BigDecimal maxPrice;

    @Override
    public void validateTerms() {
        super.validateTerms();
        if (sellingInvestorId == null) {
            throw new InvalidOfferingTermsException("A secondary offering needs a selling investor");
        }
        if (minPrice == null || maxPrice == null) {
            throw new InvalidOfferingTermsException("A secondary offering needs a minimum and maximum price");
        }
        if (minPrice.compareTo(maxPrice) > 0) {
            throw new InvalidOfferingTermsException("minPrice cannot be higher than maxPrice");
        }
        if (getPricePerShare().compareTo(minPrice) < 0 || getPricePerShare().compareTo(maxPrice) > 0) {
            throw new InvalidOfferingTermsException("pricePerShare must be within the allowed price band");
        }
    }

    @Override
    public void validateRequest(Investor investor, BigDecimal requestedAmount) {
        super.validateRequest(investor, requestedAmount);
        if (investor.getId().equals(sellingInvestorId)) {
            throw new InvestorNotEligibleException("The selling investor cannot buy their own shares");
        }
    }
}
