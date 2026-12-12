
package com.repairroot.repair.service;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.repairroot.product.domain.Product;
import com.repairroot.product.repository.ProductRepository;
import com.repairroot.repair.domain.RepairRecord;
import com.repairroot.repair.repository.RepairRecordRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.time.Instant;
import java.util.List;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class RepairServiceVerificationTest {

    private ProductRepository products;
    private RepairRecordRepository repairs;
    private RepairService service;

    private UUID productId;
    private Product product;

    @BeforeEach
    void setUp() {
        products = mock(ProductRepository.class);
        repairs = mock(RepairRecordRepository.class);
        service = new RepairService(products, repairs, new ObjectMapper());

        productId = UUID.randomUUID();
        product = new Product("RR-TEST-001", "Test Product", "REPAIRROOT", "TEST");

        when(products.existsById(productId)).thenReturn(true);
    }

    private RepairRecord createRecord(
            String diagnosis,
            String previousHash,
            Instant timestamp
    ) {
        List<String> parts = List.of("Test Component");

        String hash = HashChain.hash(
                productId,
                "Test Technician",
                diagnosis,
                "Component inspected and repaired",
                parts,
                previousHash,
                timestamp.toString()
        );

        try {
            return new RepairRecord(
                    product,
                    "Test Technician",
                    diagnosis,
                    "Component inspected and repaired",
                    new ObjectMapper().writeValueAsString(parts),
                    previousHash,
                    hash,
                    timestamp
            );
        } catch (Exception ex) {
            throw new RuntimeException(ex);
        }
    }

    @Test
    void validSingleRecordChainPassesVerification() {
        RepairRecord record = createRecord(
                "Motor inspection",
                HashChain.GENESIS,
                Instant.parse("2026-01-01T10:00:00Z")
        );

        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of(record));

        assertTrue(service.verify(productId));
    }

    @Test
    void validMultipleRecordChainPassesVerification() {
        RepairRecord first = createRecord(
                "Motor inspection",
                HashChain.GENESIS,
                Instant.parse("2026-01-01T10:00:00Z")
        );

        RepairRecord second = createRecord(
                "Bearing replacement",
                first.getRecordHash(),
                Instant.parse("2026-01-01T11:00:00Z")
        );

        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of(first, second));

        assertTrue(service.verify(productId));
    }

    @Test
    void modifiedDiagnosisFailsVerification() {
        RepairRecord original = createRecord(
                "Motor inspection",
                HashChain.GENESIS,
                Instant.parse("2026-01-01T10:00:00Z")
        );

        RepairRecord modified = new RepairRecord(
                product,
                original.getTechnicianName(),
                "Unauthorized diagnosis change",
                original.getWorkPerformed(),
                original.getPartsJson(),
                original.getPreviousHash(),
                original.getRecordHash(),
                original.getCreatedAt()
        );

        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of(modified));

        assertFalse(service.verify(productId));
    }

    @Test
    void modifiedStoredHashFailsVerification() {
        RepairRecord original = createRecord(
                "Motor inspection",
                HashChain.GENESIS,
                Instant.parse("2026-01-01T10:00:00Z")
        );

        RepairRecord modified = new RepairRecord(
                product,
                original.getTechnicianName(),
                original.getDiagnosis(),
                original.getWorkPerformed(),
                original.getPartsJson(),
                original.getPreviousHash(),
                "invalid-modified-hash",
                original.getCreatedAt()
        );

        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of(modified));

        assertFalse(service.verify(productId));
    }

    @Test
    void brokenPreviousHashLinkFailsVerification() {
        RepairRecord first = createRecord(
                "Motor inspection",
                HashChain.GENESIS,
                Instant.parse("2026-01-01T10:00:00Z")
        );

        RepairRecord second = createRecord(
                "Bearing replacement",
                "BROKEN-PREVIOUS-HASH",
                Instant.parse("2026-01-01T11:00:00Z")
        );

        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of(first, second));

        assertFalse(service.verify(productId));
    }

    @Test
    void emptyRepairHistoryPassesVerification() {
        when(repairs.findAllByProductIdOrderByCreatedAtAsc(productId))
                .thenReturn(List.of());

        assertTrue(service.verify(productId));
    }
}
