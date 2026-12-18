package com.example.store.service;

import com.example.store.exception.DuplicateNameException;
import com.example.store.exception.SupplierNotFoundException;
import com.example.store.model.Supplier;
import com.example.store.repository.SupplierRepository;
import com.example.store.web.dto.CreateSupplierRequest;
import com.example.store.web.dto.SupplierDto;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SupplierService {

    private final SupplierRepository repository;

    public SupplierService(SupplierRepository repository) {
        this.repository = repository;
    }

    @Transactional(readOnly = true)
    public List<SupplierDto> findAll() {
        return repository.findAll().stream().map(this::toDto).toList();
    }

    @Transactional(readOnly = true)
    public SupplierDto findById(Long id) {
        return toDto(get(id));
    }

    @Transactional
    public SupplierDto create(CreateSupplierRequest request) {
        if (repository.existsByNameIgnoreCase(request.name())) {
            throw new DuplicateNameException("a supplier with this name already exists");
        }
        Supplier supplier = new Supplier(request.name(), request.phone(), request.city());
        return toDto(repository.save(supplier));
    }

    @Transactional
    public SupplierDto update(Long id, CreateSupplierRequest request) {
        Supplier supplier = get(id);
        if (repository.existsByNameIgnoreCaseAndIdNot(request.name(), id)) {
            throw new DuplicateNameException("a supplier with this name already exists");
        }
        supplier.setName(request.name());
        supplier.setPhone(request.phone());
        supplier.setCity(request.city());
        return toDto(repository.save(supplier));
    }

    @Transactional
    public void delete(Long id) {
        repository.delete(get(id));
    }

    private Supplier get(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException(id));
    }

    private SupplierDto toDto(Supplier supplier) {
        return new SupplierDto(
                supplier.getId(),
                supplier.getName(),
                supplier.getPhone(),
                supplier.getCity());
    }
}
