package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

import com.investment.capital_markets_allocation_engine.investor.Investor;

import jakarta.persistence.DiscriminatorColumn;
import jakarta.persistence.Entity;
import jakarta.persistence.EnumType;
import jakarta.persistence.Enumerated;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.Id;
import jakarta.persistence.Inheritance;
import jakarta.persistence.InheritanceType;
import jakarta.persistence.Version;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@Inheritance(strategy = InheritanceType.SINGLE_TABLE)
@DiscriminatorColumn(name = "offering_type")
@Getter
@Setter
@NoArgsConstructor
public abstract class Offering {
    @Id
    @GeneratedValue
    private UUID id;

    private String companyName;
    private BigDecimal pricePerShare;
    private int totalSupply;

    @Enumerated(EnumType.STRING)
    private OfferingStatus status = OfferingStatus.OPEN;

    private Instant opensAt;
    private Instant closesAt;

    private Integer unallocatedShares; // filled in when the offering is allocated

    @Version
    private long version;

    public BigDecimal totalRaiseAmount() {
        return pricePerShare.multiply(BigDecimal.valueOf(totalSupply));
    }

    /** Rules every offering shares. Subclasses add their own and call super. */
    public void validateTerms() {
        if (!closesAt.isAfter(opensAt)) {
            throw new InvalidOfferingTermsException("closesAt must be after opensAt");
        }
    }

    /** Rules about who may invest and how much. Subclasses add their own and call super. */
    public void validateRequest(Investor investor, BigDecimal requestedAmount) {
        if (requestedAmount.compareTo(pricePerShare) < 0) {
            throw new MinimumInvestmentNotMetException(pricePerShare);
        }
    }
}
