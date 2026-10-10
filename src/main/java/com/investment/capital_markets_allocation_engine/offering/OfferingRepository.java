package com.investment.capital_markets_allocation_engine.offering;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import jakarta.persistence.LockModeType;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

public interface OfferingRepository extends JpaRepository<Offering, UUID> {
    List<Offering> findByStatus(OfferingStatus status);

    /** Exclusive lock: used by close. Waits for in-flight submissions, blocks new ones. */
    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select o from Offering o where o.id = :id")
    Optional<Offering> findByIdForUpdate(@Param("id") UUID id);

    /** Shared lock: used by submit. Many submissions can hold it together; a close cannot. */
    @Lock(LockModeType.PESSIMISTIC_READ)
    @Query("select o from Offering o where o.id = :id")
    Optional<Offering> findByIdForShare(@Param("id") UUID id);
}
