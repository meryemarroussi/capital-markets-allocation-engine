package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;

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
}
