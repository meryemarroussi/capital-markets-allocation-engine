package com.investment.capital_markets_allocation_engine.offering;

import com.investment.capital_markets_allocation_engine.allocation.AllocationRequest;
import com.investment.capital_markets_allocation_engine.allocation.AllocationRequestRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.UUID;

@Service
public class OfferingClosingService {

    private final OfferingRepository offeringRepository;
    private final AllocationRequestRepository allocationRequestRepository;

    public OfferingClosingService(OfferingRepository offeringRepository,
                                   AllocationRequestRepository allocationRequestRepository) {
        this.offeringRepository = offeringRepository;
        this.allocationRequestRepository = allocationRequestRepository;
    }

    @Transactional
    public OfferingResponse closeOffering(UUID offeringId) {
        Offering offering = offeringRepository.findByIdForUpdate(offeringId)
            .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        if (offering.getStatus() != OfferingStatus.OPEN) {
            throw new OfferingCannotBeClosedException(offeringId);
        }

        List<AllocationRequest> requests = allocationRequestRepository.findByOfferingId(offeringId);

        BigDecimal price = offering.getPricePerShare();
        BigDecimal supply = BigDecimal.valueOf(offering.getTotalSupply());

        BigDecimal totalRequested = requests.stream()
            .map(AllocationRequest::getRequestedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean oversubscribed = totalRequested.compareTo(offering.totalRaiseAmount()) > 0;

        int sharesAllocated = 0;
        for (AllocationRequest request : requests) {
            int shares = oversubscribed
                // requested / totalRequested = this investor's slice of demand; apply it to the supply
                ? request.getRequestedAmount().multiply(supply)
                    .divide(totalRequested, 0, RoundingMode.DOWN).intValueExact()
                // enough supply for everyone: buy as many whole shares as the amount covers
                : request.getRequestedAmount()
                    .divide(price, 0, RoundingMode.DOWN).intValueExact();

            request.setAllocatedShares(shares);
            request.setAllocatedAmount(price.multiply(BigDecimal.valueOf(shares)));
            sharesAllocated += shares;
        }
        allocationRequestRepository.saveAll(requests);

        offering.setUnallocatedShares(offering.getTotalSupply() - sharesAllocated);
        offering.setStatus(OfferingStatus.ALLOCATED);
        return OfferingResponse.from(offeringRepository.save(offering));
    }
}
