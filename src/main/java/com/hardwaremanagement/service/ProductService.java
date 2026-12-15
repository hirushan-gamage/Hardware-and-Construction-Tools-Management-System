package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.CatalogProductDTO;
import com.hardwaremanagement.dto.ProductDTO;
import com.hardwaremanagement.model.Category;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.Supplier;
import com.hardwaremanagement.model.enums.InventoryItemType;
import com.hardwaremanagement.repository.CategoryRepository;
import com.hardwaremanagement.repository.ProductRepository;
import com.hardwaremanagement.repository.SupplierRepository;
import com.hardwaremanagement.util.ProductIdGenerator;
import com.hardwaremanagement.util.ProductNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.List;
import java.util.Optional;

@Service
public class ProductService {

    private static final Logger log = LoggerFactory.getLogger(ProductService.class);

    private final ProductRepository productRepository;
    private final CategoryRepository categoryRepository;
    private final SupplierRepository supplierRepository;
    private final ProductIdGenerator productIdGenerator;

    public ProductService(ProductRepository productRepository, CategoryRepository categoryRepository,
                          SupplierRepository supplierRepository, ProductIdGenerator productIdGenerator) {
        this.productRepository = productRepository;
        this.categoryRepository = categoryRepository;
        this.supplierRepository = supplierRepository;
        this.productIdGenerator = productIdGenerator;
    }

    @Transactional
    public Product save(ProductDTO dto) {
        Category category = categoryRepository.findById(dto.getCategoryId())
                .orElseThrow(() -> new RuntimeException("Category not found: " + dto.getCategoryId()));

        InventoryItemType invType = dto.getInventoryItemType() != null
                ? dto.getInventoryItemType()
                : InventoryItemType.SUPPLIER_ITEM;

        Supplier supplier = null;
        if (invType == InventoryItemType.SUPPLIER_ITEM) {
            if (dto.getSupplierId() == null) {
                throw new IllegalArgumentException("Supplier is required for supplier-sourced inventory items");
            }
            supplier = supplierRepository.findById(dto.getSupplierId())
                    .orElseThrow(() -> new IllegalArgumentException("Supplier not found"));
        }

        BigDecimal sellingPrice = calculateSellingPrice(dto.getCostPrice(), dto.getProfitPercent());

        Product product;
        if (dto.getId() != null) {
            product = productRepository.findById(dto.getId())
                    .orElseThrow(() -> new ProductNotFoundException("Product not found: " + dto.getId()));
            product.setName(dto.getName());
            product.setCategory(category);
            product.setDescription(dto.getDescription());
            product.setBrand(dto.getBrand());
            product.setSize(dto.getSize());
            product.setLocation(dto.getLocation());
            product.setQuantity(dto.getQuantity());
            product.setReorderLimit(dto.getReorderLimit());
            product.setCostPrice(dto.getCostPrice());
            product.setProfitPercent(dto.getProfitPercent());
            product.setSellingPrice(sellingPrice);
            product.setImageUrl(dto.getImageUrl());
            product.setInventoryItemType(invType);
            product.setSupplier(supplier);
        } else {
            String productId = productIdGenerator.generateForCategory(category);
            product = Product.builder()
                    .productId(productId)
                    .name(dto.getName())
                    .category(category)
                    .description(dto.getDescription())
                    .brand(dto.getBrand())
                    .size(dto.getSize())
                    .location(dto.getLocation())
                    .quantity(dto.getQuantity())
                    .reorderLimit(dto.getReorderLimit())
                    .costPrice(dto.getCostPrice())
                    .profitPercent(dto.getProfitPercent())
                    .sellingPrice(sellingPrice)
                    .imageUrl(dto.getImageUrl())
                    .supplier(supplier)
                    .inventoryItemType(invType)
                    .build();
        }

        log.info("Saving product: {} (selling price: {})", product.getName(), sellingPrice);
        return productRepository.save(product);
    }

    public Page<Product> findByInventoryType(InventoryItemType type, Pageable pageable) {
        return productRepository.findByInventoryItemType(type, pageable);
    }

    public Page<Product> findAll(Pageable pageable) {
        return productRepository.findAll(pageable);
    }

    public List<Product> findAllList() {
        return productRepository.findAll();
    }

    public Product findById(Long id) {
        return productRepository.findById(id)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + id));
    }

    public Page<Product> findByCategory(Long categoryId, Pageable pageable) {
        return productRepository.findByCategoryId(categoryId, pageable);
    }

    public List<Product> findLowStock() {
        return productRepository.findLowStock();
    }

    public List<Product> findOutOfStock() {
        return productRepository.findOutOfStock();
    }

    public List<Product> findInStock() {
        return productRepository.findInStock();
    }

    public Page<Product> search(String keyword, Long categoryId, Pageable pageable) {
        if (keyword != null && !keyword.isBlank()) {
            return productRepository.search(keyword, categoryId, pageable);
        }
        return productRepository.findAllFiltered(categoryId, pageable);
    }

    @Transactional
    public void delete(Long id) {
        Product product = findById(id);
        log.info("Deleting product: {}", product.getName());
        productRepository.delete(product);
    }

    public String getStockStatus(Product product) {
        if (product.getQuantity() == 0) {
            return "OUT_OF_STOCK";
        } else if (product.getQuantity() <= product.getReorderLimit()) {
            return "LOW_STOCK";
        }
        return "IN_STOCK";
    }

    public long countAll() {
        return productRepository.count();
    }

    public long countLowStock() {
        return productRepository.countLowStock();
    }

    public long countOutOfStock() {
        return productRepository.countOutOfStock();
    }

    private BigDecimal calculateSellingPrice(BigDecimal costPrice, BigDecimal profitPercent) {
        BigDecimal multiplier = BigDecimal.ONE.add(profitPercent.divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP));
        return costPrice.multiply(multiplier).setScale(2, RoundingMode.HALF_UP);
    }

    @Transactional(readOnly = true)
    public Page<CatalogProductDTO> searchPublicCatalog(String keyword, Long categoryId, String brand, Pageable pageable) {
        String normalizedKeyword = (keyword != null && !keyword.isBlank()) ? keyword.trim() : null;
        String normalizedBrand = (brand != null && !brand.isBlank()) ? brand.trim() : null;
        return productRepository.searchPublicCatalog(normalizedKeyword, categoryId, normalizedBrand, pageable)
                .map(this::toCatalogDTO);
    }

    @Transactional(readOnly = true)
    public List<String> findDistinctPublicBrands() {
        return productRepository.findDistinctPublicBrands();
    }

    @Transactional(readOnly = true)
    public Optional<CatalogProductDTO> findPublicProduct(String idOrProductId) {
        if (idOrProductId == null || idOrProductId.isBlank()) {
            return Optional.empty();
        }
        String trimmed = idOrProductId.trim();
        try {
            Long id = Long.parseLong(trimmed);
            return productRepository.findPublicById(id).map(this::toCatalogDTO);
        } catch (NumberFormatException e) {
            return productRepository.findPublicByProductId(trimmed).map(this::toCatalogDTO);
        }
    }

    @Transactional(readOnly = true)
    public List<CatalogProductDTO> findRelatedPublicProducts(Long categoryId, Long excludeId, int limit) {
        if (categoryId == null || excludeId == null || limit <= 0) {
            return List.of();
        }
        return productRepository.findRelatedPublicProducts(categoryId, excludeId, PageRequest.of(0, limit))
                .getContent()
                .stream()
                .map(this::toCatalogDTO)
                .toList();
    }

    private CatalogProductDTO toCatalogDTO(Product product) {
        return new CatalogProductDTO(
                product.getId(),
                product.getProductId(),
                product.getName(),
                product.getCategory() != null ? product.getCategory().getId() : null,
                product.getCategory() != null ? product.getCategory().getName() : "Uncategorized",
                product.getBrand(),
                product.getSize(),
                product.getDescription(),
                product.getSellingPrice(),
                product.getImageUrl(),
                getStockStatus(product)
        );
    }
}
