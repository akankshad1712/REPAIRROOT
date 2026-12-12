package com.repairroot.product.service;

import com.repairroot.product.api.ProductRequest;
import com.repairroot.product.api.ProductResponse;
import com.repairroot.product.domain.Product;
import com.repairroot.product.repository.ProductRepository;
import com.repairroot.shared.error.ResourceNotFoundException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class ProductService {
    private final ProductRepository products;
    public ProductService(ProductRepository products) { this.products = products; }

    @Transactional
    public ProductResponse register(ProductRequest request) {
        if (products.existsBySerialNumberIgnoreCase(request.serialNumber().trim())) {
            throw new IllegalArgumentException("Serial number is already registered");
        }
        return ProductResponse.from(products.save(new Product(request.serialNumber(),
                request.name(), request.brand(), request.model())));
    }

    @Transactional(readOnly = true)
    public List<ProductResponse> list() {
        return products.findAll().stream().map(ProductResponse::from).toList();
    }

    @Transactional(readOnly = true)
    public ProductResponse get(UUID id) {
        return ProductResponse.from(products.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Product not found: " + id)));
    }
}
