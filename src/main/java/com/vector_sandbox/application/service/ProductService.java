package com.vector_sandbox.application.service;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.vector_sandbox.application.dto.ProductRequest;
import com.vector_sandbox.application.dto.ProductResponse;
import com.vector_sandbox.domain.Product;
import com.vector_sandbox.infra.persistence.ProductRepository;
import org.springframework.ai.document.Document;
import org.springframework.ai.vectorstore.SearchRequest;
import org.springframework.ai.vectorstore.VectorStore;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;

@Service
public class ProductService {
    private final ProductRepository productRepository;
    private final ProductMapper productMapper;
    private final VectorStore vectorStore;
    private final ObjectMapper objectMapper;

    public ProductService(ProductRepository productRepository, ProductMapper productMapper, VectorStore vectorStore, ObjectMapper objectMapper) {
        this.productRepository = productRepository;
        this.productMapper = productMapper;
        this.vectorStore = vectorStore;
        this.objectMapper = objectMapper;
    }

    @Transactional
    public ProductResponse create(ProductRequest request) {
        var product = new Product();
        product.setName(request.name());
        product.setDescription(request.description());

        Product productCreated = productRepository.save(product);

        createEmbedding(productCreated);

        return productMapper.toResponse(productCreated);
    }

    private void createEmbedding(Product product){
        String embeddingText = getEmbeddingTextFromProduct(product);

        Map<String, Object> metadata = convertProductToMap(product);

        vectorStore.add(List.of(
                new Document(embeddingText, metadata)
        ));
    }

    private String getEmbeddingTextFromProduct(Product product){
        return product.getName() + ". " + product.getDescription();
    }

    private Map<String, Object> convertProductToMap(Product product) {
        return objectMapper.convertValue(product, new TypeReference<Map<String, Object>>() {});
    }


    public List<ProductResponse> getAll() {
        return productRepository.findAll().stream()
                .map(productMapper::toResponse)
                .toList();
    }

    public List<ProductResponse> query(String query) {
        List<Document> documents = vectorStore.similaritySearch(SearchRequest.builder()
                .query(query)
                .topK(30)
                .build()
        );

        return documents.stream()
                .map(document -> convertMapToProduct(document.getMetadata()))
                .map(product -> productMapper.toResponse(product))
                .toList();
    }

    private Product convertMapToProduct(Map<String, Object> map) {
        return objectMapper.convertValue(map, Product.class);
    }
}
