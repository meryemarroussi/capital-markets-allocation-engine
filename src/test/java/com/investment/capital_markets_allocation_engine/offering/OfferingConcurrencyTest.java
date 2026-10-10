package com.investment.capital_markets_allocation_engine.offering;

import com.investment.capital_markets_allocation_engine.allocation.AllocationRequestResponse;
import com.investment.capital_markets_allocation_engine.allocation.AllocationRequestService;
import com.investment.capital_markets_allocation_engine.allocation.CreateAllocationRequestRequest;
import com.investment.capital_markets_allocation_engine.allocation.OfferingNotOpenException;
import com.investment.capital_markets_allocation_engine.investor.CreateInvestorRequest;
import com.investment.capital_markets_allocation_engine.investor.InvestorService;
import org.junit.jupiter.api.RepeatedTest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.OptimisticLockingFailureException;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.*;
import java.util.stream.IntStream;

import static org.assertj.core.api.Assertions.assertThat;

// Deliberately NOT @Transactional: each thread must run its own real transaction.
@SpringBootTest
class OfferingConcurrencyTest {

    @Autowired private OfferingService offeringService;
    @Autowired private InvestorService investorService;
    @Autowired private AllocationRequestService allocationRequestService;
    @Autowired private OfferingClosingService offeringClosingService;

    // 100 shares at $10 = $1,000 total raise
    private OfferingResponse newIpo() {
        return offeringService.createOffering(new CreateOfferingRequest(
            OfferingType.IPO, "Acme Corp", new BigDecimal("10.00"), 100,
            Instant.now(), Instant.now().plus(7, ChronoUnit.DAYS),
            null, null, null, null, null));
    }

    private UUID newInvestor() {
        return investorService.createInvestor(
            new CreateInvestorRequest("Investor", UUID.randomUUID() + "@test.com", false)).id();
    }

    private void submit(UUID offeringId, UUID investorId, String amount) {
        allocationRequestService.submitRequest(offeringId,
            new CreateAllocationRequestRequest(investorId, new BigDecimal(amount)));
    }

    /** Starts all tasks at the same instant. Returns each task's exception, or null if it succeeded. */
    private List<Throwable> runAll(List<Runnable> tasks) throws Exception {
        ExecutorService pool = Executors.newFixedThreadPool(tasks.size());
        CountDownLatch ready = new CountDownLatch(tasks.size());
        CountDownLatch go = new CountDownLatch(1);

        List<Future<Throwable>> futures = new ArrayList<>();
        for (Runnable task : tasks) {
            futures.add(pool.submit(() -> {
                ready.countDown();
                go.await();
                try {
                    task.run();
                    return null;
                } catch (Throwable t) {
                    return t;
                }
            }));
        }
        ready.await();
        go.countDown();

        List<Throwable> outcomes = new ArrayList<>();
        for (Future<Throwable> future : futures) {
            outcomes.add(future.get(30, TimeUnit.SECONDS));
        }
        pool.shutdown();
        return outcomes;
    }

    @Test
    void onlyOneOfManyParallelClosesSucceeds() throws Exception {
        OfferingResponse offering = newIpo();
        for (int i = 0; i < 5; i++) {
            submit(offering.id(), newInvestor(), "300");   // $1,500 demanded vs $1,000 available
        }

        List<Runnable> closes = IntStream.range(0, 10)
            .mapToObj(i -> (Runnable) () -> offeringClosingService.closeOffering(offering.id()))
            .toList();
        List<Throwable> outcomes = runAll(closes);

        assertThat(outcomes.stream().filter(Objects::isNull).count()).isEqualTo(1);
        assertThat(outcomes.stream().filter(Objects::nonNull).toList())
            .allMatch(t -> t instanceof OfferingCannotBeClosedException
                        || t instanceof OptimisticLockingFailureException);

        // The allocation was calculated exactly once: 5 investors x 20 shares = 100
        List<AllocationRequestResponse> requests =
            allocationRequestService.getRequestsForOffering(offering.id());
        assertThat(requests).allMatch(r -> r.allocatedShares() == 20);
        assertThat(offeringService.getOffering(offering.id()).unallocatedShares()).isZero();
    }

    @RepeatedTest(10)
    void noAcceptedRequestIsLeftUnallocatedWhenSubmitsRaceWithAClose() throws Exception {
        OfferingResponse offering = newIpo();
        List<UUID> investors = IntStream.range(0, 20).mapToObj(i -> newInvestor()).toList();

        List<Runnable> tasks = new ArrayList<>();
        for (UUID investorId : investors) {
            tasks.add(() -> submit(offering.id(), investorId, "100"));
        }
        int closeIndex = 10;   // put the close in the middle of the pack
        tasks.add(closeIndex, () -> offeringClosingService.closeOffering(offering.id()));

        List<Throwable> outcomes = runAll(tasks);

        // The close itself must have succeeded
        assertThat(outcomes.get(closeIndex)).isNull();

        // Every submit either got accepted or was cleanly told the offering is closed
        long accepted = 0;
        for (int i = 0; i < outcomes.size(); i++) {
            if (i == closeIndex) continue;
            Throwable outcome = outcomes.get(i);
            if (outcome == null) {
                accepted++;
            } else {
                assertThat(outcome).isInstanceOf(OfferingNotOpenException.class);
            }
        }

        // The key invariant: nothing was accepted and then ignored
        List<AllocationRequestResponse> persisted =
            allocationRequestService.getRequestsForOffering(offering.id());
        assertThat(persisted).hasSize((int) accepted);
        assertThat(persisted).allMatch(r -> r.allocatedShares() != null);

        // And shares are fully accounted for: allocated + unallocated = total supply
        int allocated = persisted.stream().mapToInt(AllocationRequestResponse::allocatedShares).sum();
        Integer unallocated = offeringService.getOffering(offering.id()).unallocatedShares();
        assertThat(allocated + unallocated).isEqualTo(100);
    }
}