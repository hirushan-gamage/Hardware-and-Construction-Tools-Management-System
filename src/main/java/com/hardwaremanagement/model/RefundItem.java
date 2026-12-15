package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "refund_items")
public class RefundItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "refund_id", nullable = false)
    private Refund refund;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantity;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitPrice;


    public static class RefundItemBuilder {
        private Long id;
        private Refund refund;
        private Product product;
        private String productName;
        private Integer quantity;
        private BigDecimal unitPrice;

        RefundItemBuilder() {
        }

        public RefundItem.RefundItemBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public RefundItem.RefundItemBuilder refund(final Refund refund) {
            this.refund = refund;
            return this;
        }

        public RefundItem.RefundItemBuilder product(final Product product) {
            this.product = product;
            return this;
        }

        public RefundItem.RefundItemBuilder productName(final String productName) {
            this.productName = productName;
            return this;
        }

        public RefundItem.RefundItemBuilder quantity(final Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public RefundItem.RefundItemBuilder unitPrice(final BigDecimal unitPrice) {
            this.unitPrice = unitPrice;
            return this;
        }

        public RefundItem build() {
            return new RefundItem(this.id, this.refund, this.product, this.productName, this.quantity, this.unitPrice);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "RefundItem.RefundItemBuilder(id=" + this.id + ", refund=" + this.refund + ", product=" + this.product + ", productName=" + this.productName + ", quantity=" + this.quantity + ", unitPrice=" + this.unitPrice + ")";
        }
    }

    public static RefundItem.RefundItemBuilder builder() {
        return new RefundItem.RefundItemBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Refund getRefund() {
        return this.refund;
    }

    public Product getProduct() {
        return this.product;
    }

    public String getProductName() {
        return this.productName;
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public BigDecimal getUnitPrice() {
        return this.unitPrice;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setRefund(final Refund refund) {
        this.refund = refund;
    }

    public void setProduct(final Product product) {
        this.product = product;
    }

    public void setProductName(final String productName) {
        this.productName = productName;
    }

    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    public void setUnitPrice(final BigDecimal unitPrice) {
        this.unitPrice = unitPrice;
    }

    public RefundItem() {
    }

    public RefundItem(final Long id, final Refund refund, final Product product, final String productName, final Integer quantity, final BigDecimal unitPrice) {
        this.id = id;
        this.refund = refund;
        this.product = product;
        this.productName = productName;
        this.quantity = quantity;
        this.unitPrice = unitPrice;
    }
}
