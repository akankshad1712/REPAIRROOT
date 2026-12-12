package com.repairroot.repair.service;

import org.junit.jupiter.api.Test;
import java.util.List;
import java.util.UUID;
import static org.junit.jupiter.api.Assertions.*;

class HashChainTest {
    @Test
    void sameCanonicalInputProducesSameHash() {
        UUID id = UUID.fromString("aaaaaaaa-aaaa-aaaa-aaaa-aaaaaaaaaaaa");
        String a = HashChain.hash(id, "Tech", "Diagnosis", "Work",
                List.of("Part A"), HashChain.GENESIS, "2026-01-01T00:00:00Z");
        String b = HashChain.hash(id, "Tech", "Diagnosis", "Work",
                List.of("Part A"), HashChain.GENESIS, "2026-01-01T00:00:00Z");
        assertEquals(a, b);
        assertEquals(64, a.length());
    }

    @Test
    void changingAnyFieldChangesHash() {
        UUID id = UUID.randomUUID();
        String a = HashChain.hash(id, "Tech", "Diagnosis", "Work",
                List.of("Part A"), HashChain.GENESIS, "2026-01-01T00:00:00Z");
        String b = HashChain.hash(id, "Tech", "Changed", "Work",
                List.of("Part A"), HashChain.GENESIS, "2026-01-01T00:00:00Z");
        assertNotEquals(a, b);
    }
}
