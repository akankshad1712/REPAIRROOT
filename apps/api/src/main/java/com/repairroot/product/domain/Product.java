package com.repairroot.product.domain;

import jakarta.persistence.*;
import java.time.Instant;
import java.util.UUID;

@Entity
@Table(name = "products", uniqueConstraints = @UniqueConstraint(name = "uk_product_serial", columnNames = "serial_number"))
public class Product {
    @Id
    private UUID id;
    @Column(name = "serial_number", nullable = false, length = 120)
    private String serialNumber;
    @Column(nullable = false, length = 180)
    private String name;
    @Column(length = 120)
    private String brand;
    @Column(length = 120)
    private String model;
    @Column(nullable = false, updatable = false)
    private Instant createdAt;

    protected Product() {}

    public Product(String serialNumber, String name, String brand, String model) {
        this.id = UUID.randomUUID();
        this.serialNumber = serialNumber.trim();
        this.name = name.trim();
        this.brand = brand == null ? null : brand.trim();
        this.model = model == null ? null : model.trim();
        this.createdAt = Instant.now();
    }

    public UUID getId() { return id; }
    public String getSerialNumber() { return serialNumber; }
    public String getName() { return name; }
    public String getBrand() { return brand; }
    public String getModel() { return model; }
    public Instant getCreatedAt() { return createdAt; }
}
