package com.investment.capital_markets_allocation_engine.allocation;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
public class AllocationRequestController {

    private final AllocationRequestService allocationRequestService;

    public AllocationRequestController(AllocationRequestService allocationRequestService) {
        this.allocationRequestService = allocationRequestService;
    }

    @PostMapping("/offerings/{offeringId}/allocation-requests")
    @ResponseStatus(HttpStatus.CREATED)
    public AllocationRequestResponse submit(@PathVariable UUID offeringId,
                                             @Valid @RequestBody CreateAllocationRequestRequest request) {
        return allocationRequestService.submitRequest(offeringId, request);
    }

    @GetMapping("/offerings/{offeringId}/allocation-requests")
    public List<AllocationRequestResponse> forOffering(@PathVariable UUID offeringId) {
        return allocationRequestService.getRequestsForOffering(offeringId);
    }

    @GetMapping("/investors/{investorId}/allocation-requests")
    public List<AllocationRequestResponse> forInvestor(@PathVariable UUID investorId) {
        return allocationRequestService.getRequestsForInvestor(investorId);
    }
}
