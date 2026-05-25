package com.vector_sandbox.infra.web;

import com.vector_sandbox.application.dto.ProductRequest;
import com.vector_sandbox.application.dto.ProductResponse;
import com.vector_sandbox.application.service.ProductService;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/products")
public class ProductController {
    private final ProductService productService;

    public ProductController(ProductService productService) {
        this.productService = productService;
    }

    @PostMapping
    public ResponseEntity<ProductResponse> save(@Valid @RequestBody ProductRequest product) {
        return ResponseEntity
                .status(HttpStatus.CREATED)
                .body(productService.create(product));
    }

    @GetMapping
    public ResponseEntity<List<ProductResponse>> getAll(
            @RequestParam(required = false) String query
    ){
        List<ProductResponse> response;

        if (query == null)
            response = productService.getAll();
        else
            response = productService.query(query);

        return ResponseEntity.ok(response);
    }
}
