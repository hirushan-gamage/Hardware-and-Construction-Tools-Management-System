package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "sale_items")
public class SaleItem extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    public SaleItem() {}

    public SaleItem(Long id, Sale sale, Product product, String productName, Integer quantity, 
                    BigDecimal unitPrice, BigDecimal lineTotal) {
        this.id = id;
        this.sale = sale;
        this.product = product;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
        this.lineTotal = lineTotal;
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public Sale getSale() {
        return sale;
    }

    public void setSale(Sale sale) {
        this.sale = sale;
    }

    public Product getProduct() {
        return product;
    }

    public void setProduct(Product product) {
        this.product = product;
    }

    public String getProductName() {
        return productName;
    }

    public void setProductName(String productName) {
        this.productName = productName;
    }

    public Integer getQuantity() {
        return quantity;
    }

    public void setQuantity(Integer quantity) {
        this.quantity = quantity;
    }

    public BigDecimal getUnitPrice() {
        return unitPrice;
    }

    public void setUnitPrice(BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public BigDecimal getLineTotal() {
        return lineTotal;
    }

    public void setLineTotal(BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public static SaleItemBuilder builder() {
        return new SaleItemBuilder();
    }

    public static class SaleItemBuilder {
        private Long id;
        private Sale sale;
        private Product product;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;
        private BigDecimal lineTotal;

        SaleItemBuilder() {}

        public SaleItemBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public SaleItemBuilder sale(Sale sale) {
            this.sale = sale;
            return this;
        }

        public SaleItemBuilder product(Product product) {
            this.product = product;
            return this;
        }

        public SaleItemBuilder productName(String productName) {
            this.productName = productName;
            return this;
        }

        public SaleItemBuilder quantity(Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public SaleItemBuilder unitPrice(BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public SaleItemBuilder lineTotal(BigDecimal lineTotal) {
            this.lineTotal = lineTotal;
            return this;
        }

        public SaleItem build() {
            return new SaleItem(id, sale, product, productName, quantity, unitPrice, lineTotal);
        }
    }
}
