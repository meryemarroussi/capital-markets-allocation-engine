package com.investment.capital_markets_allocation_engine.offering;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.UUID;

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

    @Version
    private long version;
}
