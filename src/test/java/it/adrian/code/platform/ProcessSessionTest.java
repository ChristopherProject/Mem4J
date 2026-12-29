package it.adrian.code.platform;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CyclicBarrier;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;
import java.util.concurrent.TimeUnit;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;

class ProcessSessionTest {
    // Accounting only. This fixture owns no OS resource.
    private final ProcessSession session = new ProcessSession(0) {};

    @Test
    void onlyTheLastReferenceReleasesOwnership() {
        assertEquals(1, session.referenceCount());
        assertSame(session, session.retain());
        assertEquals(2, session.referenceCount());
        assertEquals(1, session.release());
        assertEquals(0, session.release());
        assertEquals(0, session.referenceCount());
    }

    @Test
    void independentSessionsDoNotShareCounters() {
        ProcessSession second = new ProcessSession(0) {};
        session.retain();
        assertEquals(0, second.release());
        assertEquals(2, session.referenceCount());
    }

    @Test
    void extraReleaseCannotLeaveANegativeCount() {
        assertEquals(0, session.release());
        session.release();
        assertEquals(0, session.referenceCount());
    }

    @Test
    void concurrentOwnersObserveEachCountExactlyOnce() throws Exception {
        int owners = 8;
        for (int i = 1; i < owners; i++) {
            session.retain();
        }
        CyclicBarrier start = new CyclicBarrier(owners);
        ExecutorService pool = Executors.newFixedThreadPool(owners);
        try {
            List<Future<Integer>> remaining = new ArrayList<>();
            for (int i = 0; i < owners; i++) {
                remaining.add(pool.submit(() -> {
                    start.await(10, TimeUnit.SECONDS);
                    return session.release();
                }));
            }
            Set<Integer> counts = new HashSet<>();
            for (Future<Integer> result : remaining) {
                counts.add(result.get(15, TimeUnit.SECONDS));
            }
            assertEquals(Set.of(0, 1, 2, 3, 4, 5, 6, 7), counts);
            assertEquals(0, session.referenceCount());
        } finally {
            pool.shutdownNow();
        }
    }
}
