package com.investment.capital_markets_allocation_engine.common;

import com.investment.capital_markets_allocation_engine.allocation.OfferingNotOpenException;
import com.investment.capital_markets_allocation_engine.investor.DuplicateEmailException;
import com.investment.capital_markets_allocation_engine.investor.InvestorNotFoundException;
import com.investment.capital_markets_allocation_engine.offering.InvalidOfferingTermsException;
import com.investment.capital_markets_allocation_engine.offering.InvestorNotEligibleException;
import com.investment.capital_markets_allocation_engine.offering.MinimumInvestmentNotMetException;
import com.investment.capital_markets_allocation_engine.offering.OfferingCannotBeClosedException;
import com.investment.capital_markets_allocation_engine.offering.OfferingNotFoundException;
import org.springframework.dao.OptimisticLockingFailureException;
import org.springframework.dao.PessimisticLockingFailureException;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;

@RestControllerAdvice
public class GlobalExceptionHandler {

    @ExceptionHandler({ OfferingNotFoundException.class, InvestorNotFoundException.class })
    public ResponseEntity<ErrorResponse> handleNotFound(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.NOT_FOUND).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler({ OfferingNotOpenException.class, OfferingCannotBeClosedException.class,
            DuplicateEmailException.class })
    public ResponseEntity<ErrorResponse> handleConflict(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler({ MinimumInvestmentNotMetException.class, InvalidOfferingTermsException.class })
    public ResponseEntity<ErrorResponse> handleBadRequest(RuntimeException ex) {
        return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(InvestorNotEligibleException.class)
    public ResponseEntity<ErrorResponse> handleNotEligible(InvestorNotEligibleException ex) {
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(new ErrorResponse(ex.getMessage()));
    }

    @ExceptionHandler(OptimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleConcurrentModification(OptimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Offering was modified concurrently — please retry."));
    }

    @ExceptionHandler(PessimisticLockingFailureException.class)
    public ResponseEntity<ErrorResponse> handleLockTimeout(PessimisticLockingFailureException ex) {
        return ResponseEntity.status(HttpStatus.CONFLICT)
                .body(new ErrorResponse("Offering is busy — please retry."));
    }
}
