package com.investment.capital_markets_allocation_engine.allocation;

import java.util.List;
import java.util.UUID;

import org.springframework.stereotype.Service;

import com.investment.capital_markets_allocation_engine.investor.InvestorNotFoundException;
import com.investment.capital_markets_allocation_engine.investor.InvestorRepository;
import com.investment.capital_markets_allocation_engine.offering.Offering;
import com.investment.capital_markets_allocation_engine.offering.OfferingNotFoundException;
import com.investment.capital_markets_allocation_engine.offering.OfferingRepository;
import com.investment.capital_markets_allocation_engine.offering.OfferingStatus;
import com.investment.capital_markets_allocation_engine.offering.PrivatePlacement;

@Service
public class AllocationRequestService {

    private final AllocationRequestRepository allocationRequestRepository;
    private final OfferingRepository offeringRepository;
    private final InvestorRepository investorRepository;

    public AllocationRequestService(AllocationRequestRepository allocationRequestRepository,
            OfferingRepository offeringRepository, InvestorRepository investorRepository) {
        this.allocationRequestRepository = allocationRequestRepository;
        this.offeringRepository = offeringRepository;
        this.investorRepository = investorRepository;
    }

    public AllocationRequestResponse submitRequest(UUID offeringId, CreateAllocationRequestRequest request) {
        if (!investorRepository.existsById(request.investorId())) {
            throw new InvestorNotFoundException(request.investorId());
        }
        Offering offering = offeringRepository.findById(offeringId)
                .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        if (offering.getStatus() != OfferingStatus.OPEN) {
            throw new OfferingNotOpenException(offeringId);
        }

        if (offering instanceof PrivatePlacement privatePlacement
                && privatePlacement.getMinInvestment() != null
                && request.requestedAmount().compareTo(privatePlacement.getMinInvestment()) < 0) {
            throw new MinimumInvestmentNotMetException(privatePlacement.getMinInvestment());
        }

        AllocationRequest allocationRequest = new AllocationRequest();
        allocationRequest.setOfferingId(offeringId);
        allocationRequest.setInvestorId(request.investorId());
        allocationRequest.setRequestedAmount(request.requestedAmount());

        return AllocationRequestResponse.from(allocationRequestRepository.save(allocationRequest));
    }

    public List<AllocationRequestResponse> getRequestsForOffering(UUID offeringId) {
        return allocationRequestRepository.findByOfferingId(offeringId)
                .stream()
                .map(AllocationRequestResponse::from)
                .toList();
    }

    public List<AllocationRequestResponse> getRequestsForInvestor(UUID investorId) {
        return allocationRequestRepository.findByInvestorId(investorId)
                .stream()
                .map(AllocationRequestResponse::from)
                .toList();
    }

}
