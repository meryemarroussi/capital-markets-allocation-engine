package com.investment.capital_markets_allocation_engine.offering;

import java.util.List;
import java.util.UUID;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import jakarta.validation.Valid;

@RestController
@RequestMapping("/offerings")
public class OfferingController {

    private final OfferingService offeringService;
    private final OfferingClosingService offeringClosingService;

    public OfferingController(OfferingService offeringService, OfferingClosingService offeringClosingService) {
        this.offeringService = offeringService;
        this.offeringClosingService = offeringClosingService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OfferingResponse create(@Valid @RequestBody CreateOfferingRequest request) {
        return offeringService.createOffering(request);
    }

    @GetMapping
    public List<OfferingResponse> listOpen() {
        return offeringService.getOpenOfferings();
    }

    @GetMapping("/{id}")
    public OfferingResponse get(@PathVariable UUID id) {
        return offeringService.getOffering(id);
    }

    @PostMapping("/{id}/close")
    public OfferingResponse close(@PathVariable UUID id) {
        return offeringClosingService.closeOffering(id);
    }
}
