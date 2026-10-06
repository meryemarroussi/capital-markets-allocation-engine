package com.investment.capital_markets_allocation_engine.offering;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.investment.capital_markets_allocation_engine.investor.InvestorNotFoundException;
import com.investment.capital_markets_allocation_engine.investor.InvestorRepository;

@Service
public class OfferingService {
    private final OfferingRepository offeringRepository;
    private final InvestorRepository investorRepository;

    public OfferingService(OfferingRepository offeringRepository, InvestorRepository investorRepository) {
        this.offeringRepository = offeringRepository;
        this.investorRepository = investorRepository;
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
                UUID sellerId = request.sellingInvestorId();
                if (sellerId != null) {
                    investorRepository.findById(sellerId)
                            .orElseThrow(() -> new InvestorNotFoundException(sellerId));
                }
                SecondaryOffering so = new SecondaryOffering();
                so.setSellingInvestorId(sellerId);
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

        offering.validateTerms();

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
