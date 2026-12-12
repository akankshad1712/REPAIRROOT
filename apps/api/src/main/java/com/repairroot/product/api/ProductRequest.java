package com.repairroot.product.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;

public record ProductRequest(
    @NotBlank @Size(max = 120) String serialNumber,
    @NotBlank @Size(max = 180) String name,
    @Size(max = 120) String brand,
    @Size(max = 120) String model
) {}
