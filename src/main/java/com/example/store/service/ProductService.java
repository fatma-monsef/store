package com.example.store.service;

import com.example.store.exception.CategoryNotFoundException;
import com.example.store.exception.DuplicateNameException;
import com.example.store.exception.InvalidPriceChangeException;
import com.example.store.exception.ProductNotFoundException;
import com.example.store.exception.SupplierNotFoundException;
import com.example.store.model.Category;
import com.example.store.model.Product;
import com.example.store.model.Supplier;
import com.example.store.repository.CategoryRepository;
import com.example.store.repository.ProductRepository;
import com.example.store.repository.SupplierRepository;
import com.example.store.web.dto.CreateProductRequest;
import com.example.store.web.dto.ProductDto;
import com.example.store.exception.InsufficientStockException;
import com.example.store.web.dto.QuantityRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;


import java.util.List;

@Service
public class ProductService {

    private final ProductRepository repository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;

    public ProductService(ProductRepository repository,
                          CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository) {
        this.repository = repository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public ProductDto findById(Long id) {
        return toDto(get(id));
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findByCategory(Long categoryId) {
        getCategory(categoryId);
        return repository.findByCategoryId(categoryId).stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public List<ProductDto> findBySupplier(Long supplierId) {
        getSupplier(supplierId);
        return repository.findBySupplierId(supplierId).stream().map(this::toDto).toList();
    }

    @Transactional
    public ProductDto create(CreateProductRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("a product with this name already exists");
        }
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());
        Product product = new Product(request.name(), request.price(), request.stock(), category, supplier);
        return toDto(repository.save(product));
    }

    @Transactional
    public ProductDto update(Long id, CreateProductRequest request) {
        Product product = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateNameException("a product with this name already exists");
        }
        checkPriceChange(product.getPrice(), request.price());
        Category category = getCategory(request.categoryId());
        Supplier supplier = getSupplier(request.supplierId());

        product.setName(request.name());
        product.setPrice(request.price());
        product.setStock(request.stock());
        product.setCategory(category);
        product.setSupplier(supplier);
        return toDto(repository.save(product));
    }

    @Transactional
    public void delete(Long id) {
        Product product = get(id);
        repository.delete(product);
    }

    @Transactional
    public ProductDto sell(Long id, QuantityRequest request) {
        Product product = get(id);
        int quantity = request.quantity();
        if (quantity > product.getStock()) {
            throw new InsufficientStockException(product.getStock(), quantity);
        }
        product.setStock(product.getStock() - quantity);
        return toDto(repository.save(product));
    }

    @Transactional
    public ProductDto restock(Long id, QuantityRequest request) {
        Product product = get(id);
        product.setStock(product.getStock() + request.quantity());
        return toDto(repository.save(product));
    }

    // the price can move by at most half of the current price, up or down
    private void checkPriceChange(int currentPrice, int newPrice) {
        long difference = Math.abs((long) newPrice - currentPrice);
        if (difference * 2 > currentPrice) {
            throw new InvalidPriceChangeException(currentPrice, newPrice);
        }
    }

    private Product get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException(id));
    }

    private Category getCategory(Long id) {
        return categoryRepository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private Supplier getSupplier(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private ProductDto toDto(Product product) {
        return new ProductDto(
                product.getId(),
                product.getName(),
                product.getPrice(),
                product.getStock(),
                product.getCategory().getId(),
                product.getCategory().getName(),
                product.getSupplier().getId(),
                product.getSupplier().getName());
    }
}