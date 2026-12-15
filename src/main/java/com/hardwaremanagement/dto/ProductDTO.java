package com.hardwaremanagement.dto;

import com.hardwaremanagement.model.enums.InventoryItemType;
import org.springframework.web.multipart.MultipartFile;
import jakarta.validation.constraints.*;
import java.math.BigDecimal;

public class ProductDTO {

    private Long id;

    @NotBlank(message = "Product name is required")
    @Size(max = 100, message = "Name cannot exceed 100 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Name must contain at least one letter")
    private String name;

    @NotNull(message = "Category is required")
    private Long categoryId;

    @NotBlank(message = "Description is required")
    @Size(max = 255, message = "Description cannot exceed 255 characters")
    @Pattern(regexp = "^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Description must contain at least 3 words")
    private String description;

    @NotBlank(message = "Location is required")
    @Size(max = 100, message = "Location cannot exceed 100 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Location must contain at least one letter")
    private String location;

    @Size(max = 50, message = "Brand cannot exceed 50 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Brand must contain at least one letter")
    private String brand;

    @Size(max = 50, message = "Size cannot exceed 50 characters")
    private String size;

    @NotNull(message = "Cost price is required")
    @DecimalMin(value = "0.01", message = "Cost price must be at least 0.01")
    @DecimalMax(value = "200000", message = "Cost price cannot exceed 200,000")
    private BigDecimal costPrice;

    @NotNull(message = "Profit percent is required")
    @DecimalMin(value = "0", message = "Profit percent must be at least 0")
    @DecimalMax(value = "100", message = "Profit percent cannot exceed 100")
    private BigDecimal profitPercent;

    @NotNull(message = "Quantity is required")
    @Min(value = 0, message = "Quantity cannot be negative")
    @Max(value = 1000, message = "Quantity cannot exceed 1000")
    private Integer quantity;

    @NotNull(message = "Reorder limit is required")
    @Min(value = 0, message = "Reorder limit cannot be negative")
    @Max(value = 1000, message = "Reorder limit cannot exceed 1000")
    private Integer reorderLimit;

    private String imageUrl;
    private Long supplierId;

    @NotNull(message = "Inventory type is required")
    private InventoryItemType inventoryItemType = InventoryItemType.SUPPLIER_ITEM;

    private String productId;
    private BigDecimal sellingPrice;
    private String categoryName;
    private String supplierName;
    private MultipartFile imageFile;

    public ProductDTO() {
    }

    public ProductDTO(Long id, String name, Long categoryId, String description, String brand, String size,
            String location, BigDecimal costPrice, BigDecimal profitPercent, Integer quantity,
            Integer reorderLimit, String imageUrl, Long supplierId, InventoryItemType inventoryItemType, String productId,
            BigDecimal sellingPrice, String categoryName, String supplierName) {
        this.id = id;
        this.name = name;
        this.categoryId = categoryId;
        this.description = description;
        this.brand = brand;
        this.size = size;
        this.location = location;
        this.costPrice = costPrice;
        this.profitPercent = profitPercent;
        this.quantity = quantity;
        this.reorderLimit = reorderLimit;
        this.imageUrl = imageUrl;
        this.supplierId = supplierId;
        this.inventoryItemType = inventoryItemType != null ? inventoryItemType : InventoryItemType.SUPPLIER_ITEM;
        this.productId = productId;
        this.sellingPrice = sellingPrice;
        this.categoryName = categoryName;
        this.supplierName = supplierName;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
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

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    public Long getSupplierId() {
        return supplierId;
    }

    public void setSupplierId(Long supplierId) {
        this.supplierId = supplierId;
    }

    public InventoryItemType getInventoryItemType() {
        return inventoryItemType;
    }

    public void setInventoryItemType(InventoryItemType inventoryItemType) {
        this.inventoryItemType = inventoryItemType != null ? inventoryItemType : InventoryItemType.SUPPLIER_ITEM;
    }

    public String getProductId() {
        return productId;
    }

    public void setProductId(String productId) {
        this.productId = productId;
    }

    public BigDecimal getSellingPrice() {
        return sellingPrice;
    }

    public void setSellingPrice(BigDecimal sellingPrice) {
        this.sellingPrice = sellingPrice;
    }

    public String getCategoryName() {
        return categoryName;
    }

    public void setCategoryName(String categoryName) {
        this.categoryName = categoryName;
    }

    public String getSupplierName() {
        return supplierName;
    }

    public void setSupplierName(String supplierName) {
        this.supplierName = supplierName;
    }

    public MultipartFile getImageFile() {
        return imageFile;
    }

    public void setImageFile(MultipartFile imageFile) {
        this.imageFile = imageFile;
    }

    public static ProductDTOBuilder builder() {
        return new ProductDTOBuilder();
    }

    public static class ProductDTOBuilder {
        private Long id;
        private String name;
        private Long categoryId;
        private String description;
        private String brand;
        private String size;
        private String location;
        private BigDecimal costPrice;
        private BigDecimal profitPercent;
        private Integer quantity;
        private Integer reorderLimit;
        private String imageUrl;
        private Long supplierId;
        private InventoryItemType inventoryItemType = InventoryItemType.SUPPLIER_ITEM;
        private String productId;
        private BigDecimal sellingPrice;
        private String categoryName;
        private String supplierName;

        ProductDTOBuilder() {
        }

        public ProductDTOBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public ProductDTOBuilder name(String name) {
            this.name = name;
            return this;
        }

        public ProductDTOBuilder categoryId(Long categoryId) {
            this.categoryId = categoryId;
            return this;
        }

        public ProductDTOBuilder description(String description) {
            this.description = description;
            return this;
        }

        public ProductDTOBuilder brand(String brand) {
            this.brand = brand;
            return this;
        }

        public ProductDTOBuilder size(String size) {
            this.size = size;
            return this;
        }

        public ProductDTOBuilder location(String location) {
            this.location = location;
            return this;
        }

        public ProductDTOBuilder costPrice(BigDecimal costPrice) {
            this.costPrice = costPrice;
            return this;
        }

        public ProductDTOBuilder profitPercent(BigDecimal profitPercent) {
            this.profitPercent = profitPercent;
            return this;
        }

        public ProductDTOBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public ProductDTOBuilder reorderLimit(Integer reorderLimit) {
            this.reorderLimit = reorderLimit;
            return this;
        }

        public ProductDTOBuilder imageUrl(String imageUrl) {
            this.imageUrl = imageUrl;
            return this;
        }

        public ProductDTOBuilder supplierId(Long supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        public ProductDTOBuilder inventoryItemType(InventoryItemType inventoryItemType) {
            this.inventoryItemType = inventoryItemType;
            return this;
        }

        public ProductDTOBuilder productId(String productId) {
            this.productId = productId;
            return this;
        }

        public ProductDTOBuilder sellingPrice(BigDecimal sellingPrice) {
            this.sellingPrice = sellingPrice;
            return this;
        }

        public ProductDTOBuilder categoryName(String categoryName) {
            this.categoryName = categoryName;
            return this;
        }

        public ProductDTOBuilder supplierName(String supplierName) {
            this.supplierName = supplierName;
            return this;
        }

        public ProductDTO build() {
            return new ProductDTO(id, name, categoryId, description, brand, size, location, costPrice,
                    profitPercent, quantity, reorderLimit, imageUrl, supplierId, inventoryItemType,
                    productId, sellingPrice, categoryName, supplierName);
        }
    }
}
