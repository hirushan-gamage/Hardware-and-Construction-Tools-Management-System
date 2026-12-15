package com.hardwaremanagement.dto;

import java.math.BigDecimal;

/**
 * Public-facing product DTO for the catalog and product detail views.
 * Excludes internal fields such as costPrice, profitPercent, supplier, location, and exact stock counts.
 */
public class CatalogProductDTO {

    private Long id;
    private String productId;
    private String name;
    private Long categoryId;
    private String categoryName;
    private String brand;
    private String size;
    private String description;
    private BigDecimal sellingPrice;
    private String imageUrl;
    private String stockStatus;

    public CatalogProductDTO() {
    }

    public CatalogProductDTO(Long id, String productId, String name, Long categoryId, String categoryName,
                             String brand, String size, String description, BigDecimal sellingPrice,
                             String imageUrl, String stockStatus) {
        this.id = id;
        this.productId = productId;
        this.name = name;
        this.categoryId = categoryId;
        this.categoryName = categoryName;
        this.brand = brand;
        this.size = size;
        this.description = description;
        this.sellingPrice = sellingPrice;
        this.imageUrl = imageUrl;
        this.stockStatus = stockStatus;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public Long getCategoryId() {
        return categoryId;
    }

    public void setCategoryId(Long categoryId) {
        this.categoryId = categoryId;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getBrand() {
        return brand;
    }

    public void setBrand(String brand) {
        this.brand = brand;
    }

    public String getSize() {
        return size;
    }

    public void setSize(String size) {
        this.size = size;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public String getStockStatus() {
        return stockStatus;
    }

    public void setStockStatus(String stockStatus) {
        this.stockStatus = stockStatus;
    }

    public boolean hasImage() {
        return imageUrl != null && !imageUrl.isBlank();
    }

    public boolean hasBrand() {
        return brand != null && !brand.isBlank();
    }

    public boolean hasSize() {
        return size != null && !size.isBlank();
    }

    public boolean hasDescription() {
        return description != null && !description.isBlank();
    }
}
