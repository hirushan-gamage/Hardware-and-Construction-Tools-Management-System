package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.SupplierDTO;
import com.hardwaremanagement.model.Supplier;
import com.hardwaremanagement.repository.SupplierRepository;
import com.hardwaremanagement.util.SupplierNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.hardwaremanagement.model.Product;

import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class SupplierService {

    private static final Logger log = LoggerFactory.getLogger(SupplierService.class);

    private final SupplierRepository supplierRepository;
    private final com.hardwaremanagement.repository.ProductRepository productRepository;

    public SupplierService(SupplierRepository supplierRepository, com.hardwaremanagement.repository.ProductRepository productRepository) {
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Supplier save(SupplierDTO dto) {
        Supplier supplier;
        if (dto.getId() != null) {
            supplier = supplierRepository.findById(dto.getId())
                    .orElseThrow(() -> new SupplierNotFoundException("Supplier not found: " + dto.getId()));
        } else {
            supplier = new Supplier();
            supplier.setActive(true);
        }

        supplier.setName(dto.getName());
        supplier.setContactPerson(dto.getContactPerson());
        supplier.setPhone(dto.getPhone());
        supplier.setEmail(dto.getEmail());
        supplier.setAddress(dto.getAddress());
        supplier.setNotes(dto.getNotes());

        log.info("Saving supplier: {}", dto.getName());
        Supplier savedSupplier = supplierRepository.save(supplier);

        java.util.List<Long> newProductIds = dto.getProductIds() != null ? dto.getProductIds() : java.util.Collections.emptyList();
        
        if (supplier.getProducts() != null) {
            for (com.hardwaremanagement.model.Product product : new java.util.ArrayList<>(supplier.getProducts())) {
                if (!newProductIds.contains(product.getId())) {
                    product.setSupplier(null);
                    productRepository.save(product);
                }
            }
        }

        for (Long productId : newProductIds) {
            com.hardwaremanagement.model.Product product = productRepository.findById(productId).orElse(null);
            if (product != null && (product.getSupplier() == null || !product.getSupplier().getId().equals(savedSupplier.getId()))) {
                product.setSupplier(savedSupplier);
                productRepository.save(product);
            }
        }

        return savedSupplier;
    }

    public List<Supplier> findAll() {
        return supplierRepository.findByActiveTrueOrderByNameAsc();
    }

    public List<Supplier> findAllIncludingInactive() {
        return supplierRepository.findAll();
    }

    public Supplier findById(Long id) {
        return supplierRepository.findById(id)
                .orElseThrow(() -> new SupplierNotFoundException("Supplier not found: " + id));
    }

    @Transactional
    public void deactivate(Long id) {
        Supplier supplier = findById(id);
        supplier.setActive(false);
        supplierRepository.save(supplier);
        log.info("Deactivated supplier: {}", supplier.getName());
    }



    public long count() {
        return supplierRepository.findByActiveTrue().size();
    }

    /** Suppliers that have at least one low-stock product, with those products grouped. */
    public Map<Supplier, List<Product>> getLowStockLinesBySupplier() {
        List<Product> low = productRepository.findLowStock();
        Map<Supplier, List<Product>> map = new LinkedHashMap<>();
        for (Product p : low) {
            if (p.getSupplier() == null) {
                continue;
            }
            map.computeIfAbsent(p.getSupplier(), s -> new ArrayList<>()).add(p);
        }
        return map;
    }

    public List<Product> getLowStockProductsForSupplier(Long supplierId) {
        return productRepository.findLowStock().stream()
                .filter(p -> p.getSupplier() != null && supplierId.equals(p.getSupplier().getId()))
                .collect(Collectors.toList());
    }
}
