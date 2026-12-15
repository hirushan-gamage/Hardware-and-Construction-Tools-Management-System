package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "refunds")
public class Refund extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    @Column(nullable = false)
    private LocalDateTime refundDate;

    @Column(nullable = false, columnDefinition = "TEXT")
    private String reason;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal refundAmount;

    @Column(nullable = false)
    private String processedBy;

    @OneToMany(mappedBy = "refund", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<RefundItem> items;

    private static List<RefundItem> $default$items() {
        return new ArrayList<>();
    }


    public static class RefundBuilder {
        private Long id;
        private Sale sale;
        private LocalDateTime refundDate;
        private String reason;
        private BigDecimal refundAmount;
        private String processedBy;
        private boolean items$set;
        private List<RefundItem> items$value;

        RefundBuilder() {
        }

        public Refund.RefundBuilder id(final Long id) {
            this.id = id;
            return this;
        }


        public Refund.RefundBuilder sale(final Sale sale) {
            this.sale = sale;
            return this;
        }


        public Refund.RefundBuilder refundDate(final LocalDateTime refundDate) {
            this.refundDate = refundDate;
            return this;
        }


        public Refund.RefundBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        public Refund.RefundBuilder refundAmount(final BigDecimal refundAmount) {
            this.refundAmount = refundAmount;
            return this;
        }


        public Refund.RefundBuilder processedBy(final String processedBy) {
            this.processedBy = processedBy;
            return this;
        }


        public Refund.RefundBuilder items(final List<RefundItem> items) {
            this.items$value = items;
            items$set = true;
            return this;
        }

        public Refund build() {
            List<RefundItem> items$value = this.items$value;
            if (!this.items$set) items$value = Refund.$default$items();
            return new Refund(this.id, this.sale, this.refundDate, this.reason, this.refundAmount, this.processedBy, items$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "Refund.RefundBuilder(id=" + this.id + ", sale=" + this.sale + ", refundDate=" + this.refundDate + ", reason=" + this.reason + ", refundAmount=" + this.refundAmount + ", processedBy=" + this.processedBy + ", items$value=" + this.items$value + ")";
        }
    }

    public static Refund.RefundBuilder builder() {
        return new Refund.RefundBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Sale getSale() {
        return this.sale;
    }

    public LocalDateTime getRefundDate() {
        return this.refundDate;
    }

    public String getReason() {
        return this.reason;
    }

    public BigDecimal getRefundAmount() {
        return this.refundAmount;
    }

    public String getProcessedBy() {
        return this.processedBy;
    }

    public List<RefundItem> getItems() {
        return this.items;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSale(final Sale sale) {
        this.sale = sale;
    }

    public void setRefundDate(final LocalDateTime refundDate) {
        this.refundDate = refundDate;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setRefundAmount(final BigDecimal refundAmount) {
        this.refundAmount = refundAmount;
    }

    public void setProcessedBy(final String processedBy) {
        this.processedBy = processedBy;
    }

    public void setItems(final List<RefundItem> items) {
        this.items = items;
    }

    public Refund() {
        this.items = Refund.$default$items();
    }

    public Refund(final Long id, final Sale sale, final LocalDateTime refundDate, final String reason, final BigDecimal refundAmount, final String processedBy, final List<RefundItem> items) {
        this.id = id;
        this.sale = sale;
        this.refundDate = refundDate;
        this.reason = reason;
        this.refundAmount = refundAmount;
        this.processedBy = processedBy;
        this.items = items;
    }
}
