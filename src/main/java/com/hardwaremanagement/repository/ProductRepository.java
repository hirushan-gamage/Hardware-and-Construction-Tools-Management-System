package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.enums.InventoryItemType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface ProductRepository extends JpaRepository<Product, Long> {
    Optional<Product> findByProductId(String productId);
    boolean existsByProductId(String productId);

    Page<Product> findByCategoryId(Long categoryId, Pageable pageable);

    Page<Product> findByInventoryItemType(InventoryItemType inventoryItemType, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE p.quantity = 0")
    List<Product> findOutOfStock();

    @Query("SELECT p FROM Product p WHERE p.quantity > 0 AND p.quantity <= p.reorderLimit")
    List<Product> findLowStock();

    @Query("SELECT p FROM Product p WHERE p.quantity > 0")
    List<Product> findInStock();

    long countByCategoryId(Long categoryId);

    @Query("SELECT p FROM Product p WHERE " +
           "(LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.productId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "LOWER(p.description) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR p.category.id = :categoryId)")
    Page<Product> search(@Param("keyword") String keyword, @Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT p FROM Product p WHERE :categoryId IS NULL OR p.category.id = :categoryId")
    Page<Product> findAllFiltered(@Param("categoryId") Long categoryId, Pageable pageable);

    @Query("SELECT COUNT(p) FROM Product p WHERE p.quantity = 0")
    long countOutOfStock();

    @Query("SELECT COUNT(p) FROM Product p WHERE p.quantity > 0 AND p.quantity <= p.reorderLimit")
    long countLowStock();

    @Query("SELECT p FROM Product p JOIN FETCH p.category c WHERE " +
           "(p.inventoryItemType IS NULL OR p.inventoryItemType <> com.hardwaremanagement.model.enums.InventoryItemType.RAW_MATERIAL) " +
           "AND p.sellingPrice IS NOT NULL " +
           "AND (:keyword IS NULL OR :keyword = '' OR " +
           "     LOWER(p.name) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(p.productId) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(p.description, '')) LIKE LOWER(CONCAT('%', :keyword, '%')) OR " +
           "     LOWER(COALESCE(p.brand, '')) LIKE LOWER(CONCAT('%', :keyword, '%'))) " +
           "AND (:categoryId IS NULL OR c.id = :categoryId) " +
           "AND (:brand IS NULL OR :brand = '' OR LOWER(p.brand) = LOWER(:brand))")
    Page<Product> searchPublicCatalog(@Param("keyword") String keyword,
                                      @Param("categoryId") Long categoryId,
                                      @Param("brand") String brand,
                                      Pageable pageable);

    @Query("SELECT DISTINCT p.brand FROM Product p WHERE " +
           "(p.inventoryItemType IS NULL OR p.inventoryItemType <> com.hardwaremanagement.model.enums.InventoryItemType.RAW_MATERIAL) " +
           "AND p.sellingPrice IS NOT NULL " +
           "AND p.brand IS NOT NULL AND TRIM(p.brand) <> '' " +
           "ORDER BY p.brand ASC")
    List<String> findDistinctPublicBrands();

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.id = :id " +
           "AND (p.inventoryItemType IS NULL OR p.inventoryItemType <> com.hardwaremanagement.model.enums.InventoryItemType.RAW_MATERIAL) " +
           "AND p.sellingPrice IS NOT NULL")
    Optional<Product> findPublicById(@Param("id") Long id);

    @Query("SELECT p FROM Product p JOIN FETCH p.category WHERE p.productId = :productId " +
           "AND (p.inventoryItemType IS NULL OR p.inventoryItemType <> com.hardwaremanagement.model.enums.InventoryItemType.RAW_MATERIAL) " +
           "AND p.sellingPrice IS NOT NULL")
    Optional<Product> findPublicByProductId(@Param("productId") String productId);

    @Query("SELECT p FROM Product p JOIN FETCH p.category c WHERE c.id = :categoryId AND p.id <> :excludeId " +
           "AND (p.inventoryItemType IS NULL OR p.inventoryItemType <> com.hardwaremanagement.model.enums.InventoryItemType.RAW_MATERIAL) " +
           "AND p.sellingPrice IS NOT NULL")
    Page<Product> findRelatedPublicProducts(@Param("categoryId") Long categoryId,
                                            @Param("excludeId") Long excludeId,
                                            Pageable pageable);
}
