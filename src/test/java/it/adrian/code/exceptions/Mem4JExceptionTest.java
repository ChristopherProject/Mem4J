package it.adrian.code.exceptions;

import org.junit.jupiter.api.Test;

import java.io.IOException;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertTrue;

class Mem4JExceptionTest {
    @Test
    void wrappingPreservesTheOriginalFailureAndItsContext() {
        IOException cause = new IOException("closed");
        Mem4JException failure = new MemoryAccessException("operation failed", cause);
        assertEquals("operation failed", failure.getMessage());
        assertSame(cause, failure.getCause());
    }

    @Test
    void plainDiagnosticsDoNotInventACause() {
        Mem4JException[] failures = {
                new MemoryAccessException("unavailable"),
                new PrivilegeException("permission denied")
        };
        assertEquals("unavailable", failures[0].getMessage());
        assertEquals("permission denied", failures[1].getMessage());
        for (Mem4JException failure : failures) {
            assertNull(failure.getCause());
        }
    }

    @Test
    void lookupFailuresIdentifyTheRequestedName() {
        String name = "esempio con spazi-\u00e8";
        assertTrue(new ProcessNotFoundException(name).getMessage().contains(name));
        assertTrue(new ModuleNotFoundException(name).getMessage().contains(name));
    }
}
