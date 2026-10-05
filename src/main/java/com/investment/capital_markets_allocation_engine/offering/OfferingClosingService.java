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
        Offering offering = offeringRepository.findById(offeringId)
            .orElseThrow(() -> new OfferingNotFoundException(offeringId));

        if (offering.getStatus() != OfferingStatus.OPEN) {
            throw new OfferingCannotBeClosedException(offeringId);
        }

        List<AllocationRequest> requests = allocationRequestRepository.findByOfferingId(offeringId);

        BigDecimal totalRaiseAmount = offering.getPricePerShare()
            .multiply(BigDecimal.valueOf(offering.getTotalSupply()));

        BigDecimal totalRequested = requests.stream()
            .map(AllocationRequest::getRequestedAmount)
            .reduce(BigDecimal.ZERO, BigDecimal::add);

        boolean oversubscribed = totalRequested.compareTo(totalRaiseAmount) > 0;

        for (AllocationRequest request : requests) {
            BigDecimal allocated = oversubscribed
                ? request.getRequestedAmount()
                    .multiply(totalRaiseAmount)
                    .divide(totalRequested, 2, RoundingMode.DOWN)
                : request.getRequestedAmount();
            request.setAllocatedAmount(allocated);
        }
        allocationRequestRepository.saveAll(requests);

        offering.setStatus(OfferingStatus.ALLOCATED);
        return OfferingResponse.from(offeringRepository.save(offering));
    }
}
