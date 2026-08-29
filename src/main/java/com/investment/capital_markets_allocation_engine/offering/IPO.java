package com.investment.capital_markets_allocation_engine.offering;

import jakarta.persistence.DiscriminatorValue;
import jakarta.persistence.Entity;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

@Entity
@DiscriminatorValue("IPO")
@Getter
@Setter
@NoArgsConstructor
public class IPO extends Offering {
    
}
