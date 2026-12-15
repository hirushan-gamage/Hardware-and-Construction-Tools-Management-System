package com.hardwaremanagement.dto;

import jakarta.validation.constraints.DecimalMax;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;

public class CheckoutDTO {

    @DecimalMin(value = "0", message = "Discount cannot be negative")
    @DecimalMax(value = "100", message = "Discount cannot exceed 100%")
    private BigDecimal discountPercent = BigDecimal.ZERO;

    private String customerEmail;
    
    @Size(max = 15, message = "Customer name must be under 15 characters")
    @Pattern(regexp = "^$|^.*[a-zA-Z].*$", message = "Customer name must be empty or contain at least one letter")
    private String customerName;

    @NotNull(message = "Amount paid is required")
    @DecimalMin(value = "0.01", message = "Amount paid must be greater than zero")
    @DecimalMax(value = "10000000", message = "Amount paid is too large")
    private BigDecimal amountPaid;

    public CheckoutDTO() {}

    public CheckoutDTO(BigDecimal discountPercent, String customerEmail, String customerName, BigDecimal amountPaid) {
        this.discountPercent = discountPercent != null ? discountPercent : BigDecimal.ZERO;
        this.customerEmail = customerEmail;
        this.customerName = customerName;
        this.amountPaid = amountPaid;
    }

    public BigDecimal getDiscountPercent() {
        return discountPercent;
    }

    public void setDiscountPercent(BigDecimal discountPercent) {
        this.discountPercent = discountPercent;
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

    public BigDecimal getAmountPaid() {
        return amountPaid;
    }

    public void setAmountPaid(BigDecimal amountPaid) {
        this.amountPaid = amountPaid;
    }

    public static CheckoutDTOBuilder builder() {
        return new CheckoutDTOBuilder();
    }

    public static class CheckoutDTOBuilder {
        private BigDecimal discountPercent = BigDecimal.ZERO;
        private String customerEmail;
        private String customerName;
        private BigDecimal amountPaid;

        CheckoutDTOBuilder() {}

        public CheckoutDTOBuilder discountPercent(BigDecimal discountPercent) {
            this.discountPercent = discountPercent;
            return this;
        }

        public CheckoutDTOBuilder customerEmail(String customerEmail) {
            this.customerEmail = customerEmail;
            return this;
        }

        public CheckoutDTOBuilder customerName(String customerName) {
            this.customerName = customerName;
            return this;
        }

        public CheckoutDTOBuilder amountPaid(BigDecimal amountPaid) {
            this.amountPaid = amountPaid;
            return this;
        }

        public CheckoutDTO build() {
            return new CheckoutDTO(discountPercent, customerEmail, customerName, amountPaid);
        }
    }
}
