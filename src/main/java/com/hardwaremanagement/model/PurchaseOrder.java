package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import com.hardwaremanagement.model.enums.PaymentStatus;
import com.hardwaremanagement.model.enums.PurchaseOrderStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "purchase_orders")
public class PurchaseOrder extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String orderNumber;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "supplier_id", nullable = false)
    private Supplier supplier;

    @Column(nullable = false)
    private LocalDateTime orderDate;
    private LocalDateTime receivedDate;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PurchaseOrderStatus status;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(columnDefinition = "TEXT")
    private String notes;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private PaymentStatus paymentStatus = PaymentStatus.UNPAID;

    @OneToMany(mappedBy = "purchaseOrder", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<PurchaseOrderItem> items;

    private static PurchaseOrderStatus $default$status() {
        return PurchaseOrderStatus.PENDING;
    }

    private static List<PurchaseOrderItem> $default$items() {
        return new ArrayList<>();
    }


    public static class PurchaseOrderBuilder {
        private Long id;
        private String orderNumber;
        private Supplier supplier;
        private LocalDateTime orderDate;
        private LocalDateTime receivedDate;
        private boolean status$set;
        private PurchaseOrderStatus status$value;
        private BigDecimal totalAmount;
        private String notes;
        private boolean paymentStatus$set;
        private PaymentStatus paymentStatus$value;
        private boolean items$set;
        private List<PurchaseOrderItem> items$value;

        PurchaseOrderBuilder() {
        }

        public PurchaseOrder.PurchaseOrderBuilder id(final Long id) {
            this.id = id;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder orderNumber(final String orderNumber) {
            this.orderNumber = orderNumber;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder supplier(final Supplier supplier) {
            this.supplier = supplier;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder orderDate(final LocalDateTime orderDate) {
            this.orderDate = orderDate;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder receivedDate(final LocalDateTime receivedDate) {
            this.receivedDate = receivedDate;
            return this;
        }

        public PurchaseOrder.PurchaseOrderBuilder status(final PurchaseOrderStatus status) {
            this.status$value = status;
            status$set = true;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder totalAmount(final BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public PurchaseOrder.PurchaseOrderBuilder paymentStatus(final PaymentStatus paymentStatus) {
            this.paymentStatus$value = paymentStatus;
            this.paymentStatus$set = true;
            return this;
        }


        public PurchaseOrder.PurchaseOrderBuilder items(final List<PurchaseOrderItem> items) {
            this.items$value = items;
            items$set = true;
            return this;
        }

        public PurchaseOrder build() {
            PurchaseOrderStatus status$value = this.status$value;
            if (!this.status$set) status$value = PurchaseOrder.$default$status();
            PaymentStatus paymentStatus$value = this.paymentStatus$value;
            if (!this.paymentStatus$set) paymentStatus$value = PaymentStatus.UNPAID;
            List<PurchaseOrderItem> items$value = this.items$value;
            if (!this.items$set) items$value = PurchaseOrder.$default$items();
            return new PurchaseOrder(this.id, this.orderNumber, this.supplier, this.orderDate, this.receivedDate, status$value, this.totalAmount, this.notes, paymentStatus$value, items$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "PurchaseOrder.PurchaseOrderBuilder(id=" + this.id + ", orderNumber=" + this.orderNumber + ", supplier=" + this.supplier + ", orderDate=" + this.orderDate + ", receivedDate=" + this.receivedDate + ", status$value=" + this.status$value + ", totalAmount=" + this.totalAmount + ", notes=" + this.notes + ", items$value=" + this.items$value + ")";
        }
    }

    public static PurchaseOrder.PurchaseOrderBuilder builder() {
        return new PurchaseOrder.PurchaseOrderBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getOrderNumber() {
        return this.orderNumber;
    }

    public Supplier getSupplier() {
        return this.supplier;
    }

    public LocalDateTime getOrderDate() {
        return this.orderDate;
    }

    public LocalDateTime getReceivedDate() {
        return this.receivedDate;
    }

    public PurchaseOrderStatus getStatus() {
        return this.status;
    }

    public BigDecimal getTotalAmount() {
        return this.totalAmount;
    }

    public String getNotes() {
        return this.notes;
    }

    public PaymentStatus getPaymentStatus() {
        return this.paymentStatus;
    }

    public List<PurchaseOrderItem> getItems() {
        return this.items;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setOrderNumber(final String orderNumber) {
        this.orderNumber = orderNumber;
    }

    public void setSupplier(final Supplier supplier) {
        this.supplier = supplier;
    }

    public void setOrderDate(final LocalDateTime orderDate) {
        this.orderDate = orderDate;
    }

    public void setReceivedDate(final LocalDateTime receivedDate) {
        this.receivedDate = receivedDate;
    }

    public void setStatus(final PurchaseOrderStatus status) {
        this.status = status;
    }

    public void setTotalAmount(final BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public void setPaymentStatus(final PaymentStatus paymentStatus) {
        this.paymentStatus = paymentStatus;
    }

    public void setItems(final List<PurchaseOrderItem> items) {
        this.items = items;
    }

    public PurchaseOrder() {
        this.status = PurchaseOrder.$default$status();
        this.items = PurchaseOrder.$default$items();
    }

    public PurchaseOrder(final Long id, final String orderNumber, final Supplier supplier, final LocalDateTime orderDate, final LocalDateTime receivedDate, final PurchaseOrderStatus status, final BigDecimal totalAmount, final String notes, final PaymentStatus paymentStatus, final List<PurchaseOrderItem> items) {
        this.id = id;
        this.orderNumber = orderNumber;
        this.supplier = supplier;
        this.orderDate = orderDate;
        this.receivedDate = receivedDate;
        this.status = status;
        this.totalAmount = totalAmount;
        this.notes = notes;
        this.paymentStatus = paymentStatus != null ? paymentStatus : PaymentStatus.UNPAID;
        this.items = items;
    }
}
