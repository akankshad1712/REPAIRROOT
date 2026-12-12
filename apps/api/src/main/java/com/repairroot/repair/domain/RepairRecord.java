package com.repairroot.repair.domain;

import com.repairroot.product.domain.Product;
import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "repair_records", indexes = @Index(name = "idx_repair_product_created", columnList = "product_id, created_at"))
public class RepairRecord {
    @Id
    private UUID id;
    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "product_id", nullable = false, updatable = false)
    private Product product;
    @Column(nullable = false, length = 160)
    private String technicianName;
    @Column(nullable = false, length = 2000)
    private String diagnosis;
    @Column(nullable = false, length = 4000)
    private String workPerformed;
    @Column(nullable = false, length = 3000)
    private String partsJson;
    @Column(nullable = false, length = 64)
    private String previousHash;
    @Column(nullable = false, unique = true, length = 64)
    private String recordHash;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected RepairRecord() {}

    public RepairRecord(Product product, String technicianName, String diagnosis,
                        String workPerformed, String partsJson, String previousHash,
                        String recordHash, Instant createdAt) {
        this.id = UUID.randomUUID();
        this.product = product;
        this.technicianName = technicianName.trim();
        this.diagnosis = diagnosis.trim();
        this.workPerformed = workPerformed.trim();
        this.partsJson = partsJson;
        this.previousHash = previousHash;
        this.recordHash = recordHash;
        this.createdAt = createdAt;
    }

    public UUID getId() { return id; }
    public Product getProduct() { return product; }
    public String getTechnicianName() { return technicianName; }
    public String getDiagnosis() { return diagnosis; }
    public String getWorkPerformed() { return workPerformed; }
    public String getPartsJson() { return partsJson; }
    public String getPreviousHash() { return previousHash; }
    public String getRecordHash() { return recordHash; }
    public Instant getCreatedAt() { return createdAt; }
}
