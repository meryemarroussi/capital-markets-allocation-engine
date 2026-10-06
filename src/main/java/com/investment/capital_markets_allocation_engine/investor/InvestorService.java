package com.investment.capital_markets_allocation_engine.investor;

import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
public class InvestorService {

    private final InvestorRepository investorRepository;

    public InvestorService(InvestorRepository investorRepository) {
        this.investorRepository = investorRepository;
    }

    public InvestorResponse createInvestor(CreateInvestorRequest request) {
        if (investorRepository.existsByEmail(request.email())) {
            throw new DuplicateEmailException(request.email());
        }

        Investor investor = new Investor();
        investor.setName(request.name());
        investor.setEmail(request.email());
        investor.setAccredited(request.accredited());

        return InvestorResponse.from(investorRepository.save(investor));
    }

    public InvestorResponse getInvestor(UUID id) {
        return investorRepository.findById(id)
            .map(InvestorResponse::from)
            .orElseThrow(() -> new InvestorNotFoundException(id));
    }
}