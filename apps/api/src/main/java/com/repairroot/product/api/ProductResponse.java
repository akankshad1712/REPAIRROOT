package com.repairroot.product.api;

import com.repairroot.product.domain.Product;
import java.time.Instant;
import java.util.UUID;

public record ProductResponse(UUID id, String serialNumber, String name, String brand,
                              String model, Instant createdAt) {
    public static ProductResponse from(Product p) {
        return new ProductResponse(p.getId(), p.getSerialNumber(), p.getName(),
                p.getBrand(), p.getModel(), p.getCreatedAt());
    }
}
