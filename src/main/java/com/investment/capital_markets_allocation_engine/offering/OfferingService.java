package com.investment.capital_markets_allocation_engine.offering;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

@Service
public class OfferingService {
    private final OfferingRepository offeringRepository;

    public OfferingService(OfferingRepository offeringRepository) {
        this.offeringRepository = offeringRepository;
    }

    public OfferingResponse createOffering(CreateOfferingRequest request) {
        Offering offering = switch (request.type()) {
            case IPO -> new IPO();
            case PRIVATE_PLACEMENT -> {
                PrivatePlacement pp = new PrivatePlacement();
                pp.setMinInvestment(request.minInvestment());
                pp.setAccreditedInvestorsOnly(Boolean.TRUE.equals(request.accreditedInvestorsOnly()));
                yield pp;
            }
            case SECONDARY -> {
                SecondaryOffering so = new SecondaryOffering();
                so.setMinPrice(request.minPrice());
                so.setMaxPrice(request.maxPrice());
                yield so;
            }
        };
        offering.setCompanyName(request.companyName());
        offering.setPricePerShare(request.pricePerShare());
        offering.setTotalSupply(request.totalSupply());
        offering.setOpensAt(request.opensAt());
        offering.setClosesAt(request.closesAt());

        return OfferingResponse.from(offeringRepository.save(offering));
    }

    public List<OfferingResponse> getOpenOfferings() {
        return offeringRepository.findByStatus(OfferingStatus.OPEN)
            .stream()
            .map(OfferingResponse::from)
            .toList();
    }

    public OfferingResponse getOffering(UUID id) {
        Offering offering = offeringRepository.findById(id)
            .orElseThrow(() -> new OfferingNotFoundException(id));
        return OfferingResponse.from(offering);
    }
}
