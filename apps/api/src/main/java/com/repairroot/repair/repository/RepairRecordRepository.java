package com.repairroot.repair.repository;

import com.repairroot.repair.domain.RepairRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

public interface RepairRecordRepository extends JpaRepository<RepairRecord, UUID> {
    List<RepairRecord> findAllByProductIdOrderByCreatedAtAsc(UUID productId);
    Optional<RepairRecord> findTopByProductIdOrderByCreatedAtDesc(UUID productId);
}
