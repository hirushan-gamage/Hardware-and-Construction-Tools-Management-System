package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;

@Entity
@Table(name = "purchase_order_items")
public class PurchaseOrderItem extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "purchase_order_id", nullable = false)
    private PurchaseOrder purchaseOrder;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private String productName;

    @Column(nullable = false)
    private Integer quantityOrdered;

    @Column(nullable = false)
    private Integer quantityReceived;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal unitCost;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal lineTotal;

    private static Integer $default$quantityReceived() {
        return 0;
    }


    public static class PurchaseOrderItemBuilder {
        private Long id;
        private PurchaseOrder purchaseOrder;
        private Product product;
        private String productName;
        private Integer quantityOrdered;
        private boolean quantityReceived$set;
        private Integer quantityReceived$value;
        private BigDecimal unitCost;
        private BigDecimal lineTotal;

        PurchaseOrderItemBuilder() {
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder purchaseOrder(final PurchaseOrder purchaseOrder) {
            this.purchaseOrder = purchaseOrder;
            return this;
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder product(final Product product) {
            this.product = product;
            return this;
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder productName(final String productName) {
            this.productName = productName;
            return this;
        }


        public PurchaseOrderItem.PurchaseOrderItemBuilder quantityOrdered(final Integer quantityOrdered) {
            this.quantityOrdered = quantityOrdered;
            return this;
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder quantityReceived(final Integer quantityReceived) {
            this.quantityReceived$value = quantityReceived;
            quantityReceived$set = true;
            return this;
        }


        public PurchaseOrderItem.PurchaseOrderItemBuilder unitCost(final BigDecimal unitCost) {
            this.unitCost = unitCost;
            return this;
        }

        public PurchaseOrderItem.PurchaseOrderItemBuilder lineTotal(final BigDecimal lineTotal) {
            this.lineTotal = lineTotal;
            return this;
        }

        public PurchaseOrderItem build() {
            Integer quantityReceived$value = this.quantityReceived$value;
            if (!this.quantityReceived$set) quantityReceived$value = PurchaseOrderItem.$default$quantityReceived();
            return new PurchaseOrderItem(this.id, this.purchaseOrder, this.product, this.productName, this.quantityOrdered, quantityReceived$value, this.unitCost, this.lineTotal);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "PurchaseOrderItem.PurchaseOrderItemBuilder(id=" + this.id + ", purchaseOrder=" + this.purchaseOrder + ", product=" + this.product + ", productName=" + this.productName + ", quantityOrdered=" + this.quantityOrdered + ", quantityReceived$value=" + this.quantityReceived$value + ", unitCost=" + this.unitCost + ", lineTotal=" + this.lineTotal + ")";
        }
    }

    public static PurchaseOrderItem.PurchaseOrderItemBuilder builder() {
        return new PurchaseOrderItem.PurchaseOrderItemBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public PurchaseOrder getPurchaseOrder() {
        return this.purchaseOrder;
    }

    public Product getProduct() {
        return this.product;
    }

    public String getProductName() {
        return this.productName;
    }

    public Integer getQuantityOrdered() {
        return this.quantityOrdered;
    }

    public Integer getQuantityReceived() {
        return this.quantityReceived;
    }

    public BigDecimal getUnitCost() {
        return this.unitCost;
    }

    public BigDecimal getLineTotal() {
        return this.lineTotal;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setPurchaseOrder(final PurchaseOrder purchaseOrder) {
        this.purchaseOrder = purchaseOrder;
    }

    public void setProduct(final Product product) {
        this.product = product;
    }

    public void setProductName(final String productName) {
        this.productName = productName;
    }

    public void setQuantityOrdered(final Integer quantityOrdered) {
        this.quantityOrdered = quantityOrdered;
    }

    public void setQuantityReceived(final Integer quantityReceived) {
        this.quantityReceived = quantityReceived;
    }

    public void setUnitCost(final BigDecimal unitCost) {
        this.unitCost = unitCost;
    }

    public void setLineTotal(final BigDecimal lineTotal) {
        this.lineTotal = lineTotal;
    }

    public PurchaseOrderItem() {
        this.quantityReceived = PurchaseOrderItem.$default$quantityReceived();
    }

    public PurchaseOrderItem(final Long id, final PurchaseOrder purchaseOrder, final Product product, final String productName, final Integer quantityOrdered, final Integer quantityReceived, final BigDecimal unitCost, final BigDecimal lineTotal) {
        this.id = id;
        this.purchaseOrder = purchaseOrder;
        this.product = product;
        this.productName = productName;
        this.quantityOrdered = quantityOrdered;
        this.quantityReceived = quantityReceived;
        this.unitCost = unitCost;
        this.lineTotal = lineTotal;
    }
}
