package com.investment.capital_markets_allocation_engine.investor;

import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/investors")
public class InvestorController {

    private final InvestorService investorService;

    public InvestorController(InvestorService investorService) {
        this.investorService = investorService;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public InvestorResponse create(@Valid @RequestBody CreateInvestorRequest request) {
        return investorService.createInvestor(request);
    }

    @GetMapping("/{id}")
    public InvestorResponse get(@PathVariable UUID id) {
        return investorService.getInvestor(id);
    }
}