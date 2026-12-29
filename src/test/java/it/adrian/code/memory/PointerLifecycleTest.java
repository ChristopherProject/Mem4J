package it.adrian.code.memory;

import it.adrian.code.platform.ProcessSession;
import org.junit.jupiter.api.AfterEach;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class PointerLifecycleTest {
    // Keep an extra owner for the fixture so no pointer needs a native close.
    private final ProcessSession fixture = new ProcessSession(0) {};

    @AfterEach
    void onlyTheFixtureShouldRemain() {
        assertEquals(1, fixture.referenceCount());
        assertEquals(0, fixture.release());
    }

    @Test
    void closingACopyTwiceReleasesOneReference() {
        try (Pointer root = new Pointer(fixture.retain(), 0L)) {
            Pointer copy = root.copy();
            assertEquals(3, fixture.referenceCount());
            copy.close();
            copy.close();
            assertEquals(2, fixture.referenceCount());
        }
    }

    @Test
    void copyCanOutliveItsOwner() {
        Pointer root = new Pointer(fixture.retain(), 0L);
        try (Pointer copy = root.copy()) {
            root.close();
            assertEquals(2, fixture.referenceCount());
        } finally {
            root.close();
        }
    }

    @Test
    void unwindingAfterAnExceptionReleasesBothReferences() {
        assertThrows(IllegalArgumentException.class, () -> {
            try (Pointer root = new Pointer(fixture.retain(), 0L);
                 Pointer copy = root.copy()) {
                assertEquals(3, fixture.referenceCount());
                throw new IllegalArgumentException("fixture");
            }
        });
    }
}
