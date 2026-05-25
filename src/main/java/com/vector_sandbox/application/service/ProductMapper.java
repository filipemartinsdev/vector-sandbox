package com.vector_sandbox.application.service;

import com.vector_sandbox.application.dto.ProductResponse;
import com.vector_sandbox.domain.Product;
import org.springframework.stereotype.Component;

@Component
public class ProductMapper {
    public ProductResponse toResponse(Product entity) {
        return new ProductResponse(entity.getId(), entity.getName(), entity.getDescription());
    }
}
