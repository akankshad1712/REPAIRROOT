package com.repairroot.repair.api;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import java.util.List;

public record RepairRequest(
    @NotBlank @Size(max = 160) String technicianName,
    @NotBlank @Size(max = 2000) String diagnosis,
    @NotBlank @Size(max = 4000) String workPerformed,
    List<@Size(max = 160) String> parts
) {}
