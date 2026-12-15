package com.hardwaremanagement.model;

import com.hardwaremanagement.model.enums.StockAdjustmentType;
import jakarta.persistence.*;
import java.time.LocalDateTime;

@Entity
@Table(name = "stock_adjustments")
public class StockAdjustment {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "product_id", nullable = false)
    private Product product;

    @Column(nullable = false)
    private Integer quantityChanged;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private StockAdjustmentType type;

    @Column(columnDefinition = "TEXT")
    private String reason;

    @Column(nullable = false)
    private String adjustedBy;

    @Column(nullable = false)
    private LocalDateTime adjustedAt;


    public static class StockAdjustmentBuilder {
        private Long id;
        private Product product;
        private Integer quantityChanged;
        private StockAdjustmentType type;
        private String reason;
        private String adjustedBy;
        private LocalDateTime adjustedAt;

        StockAdjustmentBuilder() {
        }

        public StockAdjustment.StockAdjustmentBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder product(final Product product) {
            this.product = product;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder quantityChanged(final Integer quantityChanged) {
            this.quantityChanged = quantityChanged;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder type(final StockAdjustmentType type) {
            this.type = type;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder adjustedBy(final String adjustedBy) {
            this.adjustedBy = adjustedBy;
            return this;
        }

        public StockAdjustment.StockAdjustmentBuilder adjustedAt(final LocalDateTime adjustedAt) {
            this.adjustedAt = adjustedAt;
            return this;
        }

        public StockAdjustment build() {
            return new StockAdjustment(this.id, this.product, this.quantityChanged, this.type, this.reason, this.adjustedBy, this.adjustedAt);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "StockAdjustment.StockAdjustmentBuilder(id=" + this.id + ", product=" + this.product + ", quantityChanged=" + this.quantityChanged + ", type=" + this.type + ", reason=" + this.reason + ", adjustedBy=" + this.adjustedBy + ", adjustedAt=" + this.adjustedAt + ")";
        }
    }

    public static StockAdjustment.StockAdjustmentBuilder builder() {
        return new StockAdjustment.StockAdjustmentBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Product getProduct() {
        return this.product;
    }

    public Integer getQuantityChanged() {
        return this.quantityChanged;
    }

    public StockAdjustmentType getType() {
        return this.type;
    }

    public String getReason() {
        return this.reason;
    }

    public String getAdjustedBy() {
        return this.adjustedBy;
    }

    public LocalDateTime getAdjustedAt() {
        return this.adjustedAt;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setProduct(final Product product) {
        this.product = product;
    }

    public void setQuantityChanged(final Integer quantityChanged) {
        this.quantityChanged = quantityChanged;
    }

    public void setType(final StockAdjustmentType type) {
        this.type = type;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setAdjustedBy(final String adjustedBy) {
        this.adjustedBy = adjustedBy;
    }

    public void setAdjustedAt(final LocalDateTime adjustedAt) {
        this.adjustedAt = adjustedAt;
    }

    public StockAdjustment() {
    }

    public StockAdjustment(final Long id, final Product product, final Integer quantityChanged, final StockAdjustmentType type, final String reason, final String adjustedBy, final LocalDateTime adjustedAt) {
        this.id = id;
        this.product = product;
        this.quantityChanged = quantityChanged;
        this.type = type;
        this.reason = reason;
        this.adjustedBy = adjustedBy;
        this.adjustedAt = adjustedAt;
    }
}
