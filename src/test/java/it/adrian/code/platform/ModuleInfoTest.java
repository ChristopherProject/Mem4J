package it.adrian.code.platform;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

class ModuleInfoTest {
    @Test
    void metadataPreservesFullWidthValuesAndUnicodePaths() {
        String path = "/esempio/cartella con spazi/citt\u00e0";
        ModuleInfo info = new ModuleInfo("citt\u00e0", path, 0x1_0000_0001L, 0x2_0000_0002L);

        assertEquals("citt\u00e0", info.name());
        assertEquals(path, info.path());
        assertEquals(0x1_0000_0001L, info.baseAddress());
        assertEquals(0x2_0000_0002L, info.size());
        assertTrue(info.toString().contains(path));
        assertTrue(info.toString().contains("0x100000001"));
    }
}
