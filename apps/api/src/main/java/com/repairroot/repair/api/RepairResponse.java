package com.repairroot.repair.api;

import com.repairroot.repair.domain.RepairRecord;
import java.time.Instant;
import java.util.List;
import java.util.UUID;

public record RepairResponse(UUID id, UUID productId, String technicianName,
    String diagnosis, String workPerformed, List<String> parts,
    String previousHash, String recordHash, Instant createdAt) {
    public static RepairResponse from(RepairRecord r, List<String> parts) {
        return new RepairResponse(r.getId(), r.getProduct().getId(), r.getTechnicianName(),
                r.getDiagnosis(), r.getWorkPerformed(), parts, r.getPreviousHash(),
                r.getRecordHash(), r.getCreatedAt());
    }
}
