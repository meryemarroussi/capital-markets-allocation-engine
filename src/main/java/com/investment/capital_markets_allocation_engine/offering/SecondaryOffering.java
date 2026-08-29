package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.util.UUID;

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
}
