package com.example.store.service;

import com.example.store.exception.CategoryNotFoundException;
import com.example.store.exception.DuplicateNameException;
import com.example.store.model.Category;
import com.example.store.repository.CategoryRepository;
import com.example.store.web.dto.CategoryDto;
import com.example.store.web.dto.CreateCategoryRequest;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class CategoryService {

    private final CategoryRepository repository;

    public CategoryService(CategoryRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<CategoryDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public CategoryDto findById(Long id) {
        return toDto(get(id));
    }

    @Transactional
    public CategoryDto create(CreateCategoryRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("a category with this name already exists");
        }
        Category category = new Category(request.name());
        return toDto(repository.save(category));
    }

    @Transactional
    public CategoryDto update(Long id, CreateCategoryRequest request) {
        Category category = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateNameException("a category with this name already exists");
        }
        category.setName(request.name());
        return toDto(repository.save(category));
    }

    @Transactional
    public void delete(Long id) {
        Category category = get(id);
        repository.delete(category);
    }

    private Category get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new CategoryNotFoundException(id));
    }

    private CategoryDto toDto(Category category) {
        return new CategoryDto(category.getId(), category.getName());
    }
}