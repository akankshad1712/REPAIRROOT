package com.repairroot.repair.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.repairroot.product.domain.Product;
import com.repairroot.product.repository.ProductRepository;
import com.repairroot.repair.api.RepairRequest;
import com.repairroot.repair.api.RepairResponse;
import com.repairroot.repair.domain.RepairRecord;
import com.repairroot.repair.repository.RepairRecordRepository;
import com.repairroot.shared.error.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.Instant;
import java.time.temporal.ChronoUnit;
import java.util.List;
import java.util.UUID;

@Service
public class RepairService {
    private final ProductRepository products;
    private final RepairRecordRepository repairs;
    private final ObjectMapper mapper;

    public RepairService(ProductRepository products, RepairRecordRepository repairs, ObjectMapper mapper) {
        this.products = products;
        this.repairs = repairs;
        this.mapper = mapper;
    }

    @Transactional
    public RepairResponse append(UUID productId, RepairRequest request) {
        // Lock the product row so concurrent repair appends for this product are serialized.
        Product product = products.findByIdForUpdate(productId)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + productId));
        List<String> parts = request.parts() == null ? List.of() : request.parts().stream()
                .map(String::trim).filter(s -> !s.isBlank()).distinct().toList();
        String previous = repairs.findTopByProductIdOrderByCreatedAtDesc(productId)
                .map(RepairRecord::getRecordHash).orElse(HashChain.GENESIS);
        Instant timestamp = Instant.now().truncatedTo(ChronoUnit.MICROS);
        String hash = HashChain.hash(productId, request.technicianName().trim(),
                request.diagnosis().trim(), request.workPerformed().trim(), parts,
                previous, timestamp.toString());
        try {
            String partsJson = mapper.writeValueAsString(parts);
            RepairRecord saved = repairs.save(new RepairRecord(product, request.technicianName(),
                    request.diagnosis(), request.workPerformed(), partsJson, previous, hash, timestamp));
            return RepairResponse.from(saved, parts);
        } catch (Exception ex) {
            throw new IllegalStateException("Could not serialize repair parts", ex);
        }
    }

    @Transactional(readOnly = true)
    public List<RepairResponse> timeline(UUID productId) {
        if (!products.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }
        return repairs.findAllByProductIdOrderByCreatedAtAsc(productId).stream().map(r -> {
            try {
                List<String> parts = mapper.readValue(r.getPartsJson(), new TypeReference<>() {});
                return RepairResponse.from(r, parts);
            } catch (Exception ex) {
                throw new IllegalStateException("Stored repair parts are invalid", ex);
            }
        }).toList();
    }

    @Transactional(readOnly = true)
    public boolean verify(UUID productId) {
        List<RepairRecord> records = repairs.findAllByProductIdOrderByCreatedAtAsc(productId);
        if (!products.existsById(productId)) {
            throw new ResourceNotFoundException("Product not found: " + productId);
        }
        String expectedPrevious = HashChain.GENESIS;
        for (RepairRecord r : records) {
            if (!expectedPrevious.equals(r.getPreviousHash())) return false;
            try {
                List<String> parts = mapper.readValue(r.getPartsJson(), new TypeReference<>() {});
                String recomputed = HashChain.hash(productId, r.getTechnicianName(), r.getDiagnosis(),
                        r.getWorkPerformed(), parts, r.getPreviousHash(), r.getCreatedAt().toString());
                if (!recomputed.equals(r.getRecordHash())) return false;
                expectedPrevious = r.getRecordHash();
            } catch (Exception ex) {
                return false;
            }
        }
        return true;
    }
}
