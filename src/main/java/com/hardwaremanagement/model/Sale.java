package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Entity
@Table(name = "sales")
public class Sale extends BaseEntity {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(unique = true, nullable = false)
    private String receiptNumber;

    @Column(nullable = false)
    private LocalDateTime saleDate;

    @Column(nullable = false)
    private String staffUsername;

    private String customerEmail;
    private String customerName;

    @Column(precision = 5, scale = 2)
    private BigDecimal discountPercent = BigDecimal.ZERO;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal subtotal;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal totalAmount;

    @Column(precision = 12, scale = 2)
    private BigDecimal amountPaid;

    @OneToMany(mappedBy = "sale", cascade = CascadeType.ALL, orphanRemoval = true)
    private List<SaleItem> items = new ArrayList<>();

    @OneToMany(mappedBy = "sale", fetch = FetchType.LAZY)
    private List<Delivery> deliveries = new ArrayList<>();

    public Sale() {}

    public Sale(Long id, String receiptNumber, LocalDateTime saleDate, String staffUsername, 
                String customerEmail, String customerName, BigDecimal discountPercent, BigDecimal subtotal, 
                BigDecimal totalAmount, List<SaleItem> items) {
        this.id = id;
        this.receiptNumber = receiptNumber;
        this.saleDate = saleDate;
        this.staffUsername = staffUsername;
        this.customerEmail = customerEmail;
        this.customerName = customerName;
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
        this.subtotal = subtotal;
        this.totalAmount = totalAmount;
        this.items = items != null ? items : new ArrayList<>();
    }

    public Long getId() {
        return id;
    }

    public void setId(Long id) {
        this.id = id;
    }

    public String getReceiptNumber() {
        return receiptNumber;
    }

    public void setReceiptNumber(String receiptNumber) {
        this.receiptNumber = receiptNumber;
    }

    public LocalDateTime getSaleDate() {
        return saleDate;
    }

    public void setSaleDate(LocalDateTime saleDate) {
        this.saleDate = saleDate;
    }

    public String getStaffUsername() {
        return staffUsername;
    }

    public void setStaffUsername(String staffUsername) {
        this.staffUsername = staffUsername;
    }

    public String getCustomerEmail() {
        return customerEmail;
    }

    public void setCustomerEmail(String customerEmail) {
        this.customerEmail = customerEmail;
    }

    public String getCustomerName() {
        return customerName;
    }

    public void setCustomerName(String customerName) {
        this.customerName = customerName;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
    }

    public BigDecimal getSubtotal() {
        return subtotal;
    }

    public void setSubtotal(BigDecimal subtotal) {
        this.subtotal = subtotal;
    }

    public BigDecimal getTotalAmount() {
        return totalAmount;
    }

    public void setTotalAmount(BigDecimal totalAmount) {
        this.totalAmount = totalAmount;
    }

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public BigDecimal getChangeGiven() {
        if (amountPaid == null || totalAmount == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal ch = amountPaid.subtract(totalAmount);
        if (ch.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return ch.setScale(2, RoundingMode.HALF_UP);
    }

    public List<SaleItem> getItems() {
        return items;
    }

    public void setItems(List<SaleItem> items) {
        this.items = items;
    }

    public List<Delivery> getDeliveries() {
        return deliveries;
    }

    public void setDeliveries(List<Delivery> deliveries) {
        this.deliveries = deliveries;
    }

    public boolean hasDelivery() {
        return deliveries != null && !deliveries.isEmpty();
    }

    public static SaleBuilder builder() {
        return new SaleBuilder();
    }

    public static class SaleBuilder {
        private Long id;
        private String receiptNumber;
        private LocalDateTime saleDate;
        private String staffUsername;
        private String customerEmail;
        private String customerName;
        private BigDecimal discountPercent = BigDecimal.ZERO;
        private BigDecimal subtotal;
        private BigDecimal totalAmount;
        private List<SaleItem> items = new ArrayList<>();

        SaleBuilder() {}

        public SaleBuilder id(Long id) {
            this.id = id;
            return this;
        }

        public SaleBuilder receiptNumber(String receiptNumber) {
            this.receiptNumber = receiptNumber;
            return this;
        }

        public SaleBuilder saleDate(LocalDateTime saleDate) {
            this.saleDate = saleDate;
            return this;
        }

        public SaleBuilder staffUsername(String staffUsername) {
            this.staffUsername = staffUsername;
            return this;
        }

        public SaleBuilder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
            return this;
        }

        public SaleBuilder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public SaleBuilder discountPercent(BigDecimal discountPercent) {
            this.discountPercent = discountPercent;
            return this;
        }

        public SaleBuilder subtotal(BigDecimal subtotal) {
            this.subtotal = subtotal;
            return this;
        }

        public SaleBuilder totalAmount(BigDecimal totalAmount) {
            this.totalAmount = totalAmount;
            return this;
        }

        public SaleBuilder items(List<SaleItem> items) {
            this.items = items;
            return this;
        }

        public Sale build() {
            return new Sale(id, receiptNumber, saleDate, staffUsername, customerEmail, customerName,
                          discountPercent, subtotal, totalAmount, items);
        }
    }
}
