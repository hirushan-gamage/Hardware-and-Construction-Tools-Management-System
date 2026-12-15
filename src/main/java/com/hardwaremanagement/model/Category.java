package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "categories")
public class Category extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @NotBlank(message = "Category name is required")
    @Size(max = 30, message = "Category name must be at most 30 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Name must contain at least one letter")
    @Column(unique = true, nullable = false)
    private String name;

    /** Short code used in auto-generated SKUs, e.g. TOOL → TOOL-0001 */
    @Size(max = 10, message = "SKU prefix must be at most 10 characters")
    @Pattern(regexp = "^$|^[A-Za-z0-9]{2,10}$", message = "SKU prefix must be 2-10 letters or digits, or empty")
    @Column(length = 10)
    private String skuPrefix;

    @Size(max = 255, message = "Description must be under 255 characters")
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Description must be empty or contain at least 3 words")
    @Column(columnDefinition = "TEXT")
    private String description;

    @OneToMany(mappedBy = "category", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    private List<Product> products = new ArrayList<>();

    public Category() {
    }

    public Category(Long id, String name) {
        this.id = id;
        this.name = name;
    }

    public Category(Long id, String name, String description) {
        this.id = id;
        this.name = name;
        this.description = description;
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

    public String getSkuPrefix() {
        return skuPrefix;
    }

    public void setSkuPrefix(String skuPrefix) {
        this.skuPrefix = skuPrefix;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public List<Product> getProducts() {
        return products;
    }

    public void setProducts(List<Product> products) {
        this.products = products;
    }

    public static CategoryBuilder builder() {
        return new CategoryBuilder();
    }

    public static class CategoryBuilder {
        private Long id;
        private String name;
        private String skuPrefix;
        private String description;
        private List<Product> products = new ArrayList<>();

        CategoryBuilder() {
        }

        public CategoryBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public CategoryBuilder name(String name) {
            this.name = name;
            return this;
        }

        public CategoryBuilder skuPrefix(String skuPrefix) {
            this.skuPrefix = skuPrefix;
            return this;
        }

        public CategoryBuilder description(String description) {
            this.description = description;
            return this;
        }

        public CategoryBuilder products(List<Product> products) {
            this.products = products;
            return this;
        }

        public Category build() {
            Category category = new Category(id, name, description);
            category.setSkuPrefix(skuPrefix);
            category.setProducts(products != null ? products : new ArrayList<>());
            return category;
        }
    }
}
