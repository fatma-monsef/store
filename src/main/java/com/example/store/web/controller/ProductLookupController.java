package com.example.store.web.controller;

import com.example.store.service.ProductService;
import com.example.store.web.dto.ProductDto;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
public class ProductLookupController {

    private final ProductService service;

    public ProductLookupController(ProductService service) {
        this.service = service;
    }

    @GetMapping("/api/categories/{id}/products")
    public List<ProductDto> getByCategory(@PathVariable Long id) {
        return service.findByCategory(id);
    }

    @GetMapping("/api/suppliers/{id}/products")
    public List<ProductDto> getBySupplier(@PathVariable Long id) {
        return service.findBySupplier(id);
    }
}