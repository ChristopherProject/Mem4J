package it.adrian.code.platform;

import org.junit.jupiter.api.Test;

import java.util.ArrayList;
import java.util.List;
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
    void concurrentOwnersReportExactlyOneFinalRelease() throws Exception {
        int owners = 8;
        for (int i = 1; i < owners; i++) {
            session.retain();
        }
        ExecutorService pool = Executors.newFixedThreadPool(4);
        try {
            List<Future<Integer>> remaining = new ArrayList<>();
            for (int i = 0; i < owners; i++) {
                remaining.add(pool.submit(session::release));
            }
            int finalReleases = 0;
            for (Future<Integer> result : remaining) {
                if (result.get(5, TimeUnit.SECONDS) == 0) {
                    finalReleases++;
                }
            }
            assertEquals(1, finalReleases);
            assertEquals(0, session.referenceCount());
        } finally {
            pool.shutdownNow();
        }
    }
}
