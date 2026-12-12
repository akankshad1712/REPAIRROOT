package com.repairroot.repair.api;

import com.repairroot.repair.service.RepairService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products/{productId}/repairs")
public class RepairController {
    private final RepairService service;
    public RepairController(RepairService service) { this.service = service; }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public RepairResponse append(@PathVariable UUID productId, @Valid @RequestBody RepairRequest request) {
        return service.append(productId, request);
    }

    @GetMapping
    public List<RepairResponse> timeline(@PathVariable UUID productId) {
        return service.timeline(productId);
    }

    @GetMapping("/verify")
    public Map<String, Object> verify(@PathVariable UUID productId) {
        boolean valid = service.verify(productId);
        return Map.of("productId", productId, "valid", valid,
                "meaning", "Hash-chain integrity check only; not proof that the repair statement is truthful.");
    }
}
