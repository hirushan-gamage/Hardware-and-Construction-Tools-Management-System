package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import com.hardwaremanagement.model.enums.InventoryItemType;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "products")
public class Product extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String productId;

    @Column(nullable = false)
    private String name;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "category_id", nullable = false)
    private Category category;

    @Column(columnDefinition = "TEXT")
    private String description;

    private String brand;
    private String size;

    private String location;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false)
    private Integer reorderLimit;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal costPrice;

    @Column(nullable = false, precision = 5, scale = 2)
    private BigDecimal profitPercent;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal sellingPrice;

    private String imageUrl;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id")
    private Supplier supplier;

    @Enumerated(EnumType.STRING)
    @Column(length = 32)
    private InventoryItemType inventoryItemType = InventoryItemType.SUPPLIER_ITEM;

    public Product() {}

    public Product(Long id, String productId, String name, Category category, String description,
                   String brand, String size, String location, Integer quantity, Integer reorderLimit,
                   BigDecimal costPrice, BigDecimal profitPercent, BigDecimal sellingPrice,
                   String imageUrl, Supplier supplier, InventoryItemType inventoryItemType) {
        this.id = id;
        this.productId = productId;
        this.name = name;
        this.category = category;
        this.description = description;
        this.brand = brand;
        this.size = size;
        this.location = location;
        this.quantity = quantity;
        this.reorderLimit = reorderLimit;
        this.costPrice = costPrice;
        this.profitPercent = profitPercent;
        this.sellingPrice = sellingPrice;
        this.imageUrl = imageUrl;
        this.supplier = supplier;
        this.inventoryItemType = inventoryItemType != null ? inventoryItemType : InventoryItemType.SUPPLIER_ITEM;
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

    public Category getCategory() {
        return category;
    }

    public void setCategory(Category category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public Integer getReorderLimit() {
        return reorderLimit;
    }

    public void setReorderLimit(Integer reorderLimit) {
        this.reorderLimit = reorderLimit;
    }

    public BigDecimal getCostPrice() {
        return costPrice;
    }

    public void setCostPrice(BigDecimal costPrice) {
        this.costPrice = costPrice;
    }

    public BigDecimal getProfitPercent() {
        return profitPercent;
    }

    public void setProfitPercent(BigDecimal profitPercent) {
        this.profitPercent = profitPercent;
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

    public Supplier getSupplier() {
        return supplier;
    }

    public void setSupplier(Supplier supplier) {
        this.supplier = supplier;
    }

    public InventoryItemType getInventoryItemType() {
        return inventoryItemType != null ? inventoryItemType : InventoryItemType.SUPPLIER_ITEM;
    }

    public void setInventoryItemType(InventoryItemType inventoryItemType) {
        this.inventoryItemType = inventoryItemType != null ? inventoryItemType : InventoryItemType.SUPPLIER_ITEM;
    }

    public static ProductBuilder builder() {
        return new ProductBuilder();
    }

    public static class ProductBuilder {
        private Long id;
        private String productId;
        private String name;
        private Category category;
        private String description;
        private String brand;
        private String size;
        private String location;
        private Integer quantity;
        private Integer reorderLimit;
        private BigDecimal costPrice;
        private BigDecimal profitPercent;
        private BigDecimal sellingPrice;
        private String imageUrl;
        private Supplier supplier;
        private InventoryItemType inventoryItemType = InventoryItemType.SUPPLIER_ITEM;

        ProductBuilder() {}

        public ProductBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ProductBuilder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public ProductBuilder name(String name) {
            this.name = name;
            return this;
        }

        public ProductBuilder category(Category category) {
            this.category = category;
            return this;
        }

        public ProductBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ProductBuilder brand(String brand) {
            this.brand = brand;
            return this;
        }

        public ProductBuilder size(String size) {
            this.size = size;
            return this;
        }

        public ProductBuilder location(String location) {
            this.location = location;
            return this;
        }

        public ProductBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ProductBuilder reorderLimit(Integer reorderLimit) {
            this.reorderLimit = reorderLimit;
            return this;
        }

        public ProductBuilder costPrice(BigDecimal costPrice) {
            this.costPrice = costPrice;
            return this;
        }

        public ProductBuilder profitPercent(BigDecimal profitPercent) {
            this.profitPercent = profitPercent;
            return this;
        }

        public ProductBuilder sellingPrice(BigDecimal sellingPrice) {
            this.sellingPrice = sellingPrice;
            return this;
        }

        public ProductBuilder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public ProductBuilder supplier(Supplier supplier) {
            this.supplier = supplier;
            return this;
        }

        public ProductBuilder inventoryItemType(InventoryItemType inventoryItemType) {
            this.inventoryItemType = inventoryItemType;
            return this;
        }

        public Product build() {
            return new Product(id, productId, name, category, description, brand, size, location,
                             quantity, reorderLimit, costPrice, profitPercent, sellingPrice,
                             imageUrl, supplier, inventoryItemType);
        }
    }
}
