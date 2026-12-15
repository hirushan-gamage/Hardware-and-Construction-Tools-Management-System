package com.hardwaremanagement.dto;

import com.hardwaremanagement.model.enums.StockAdjustmentType;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;

public class StockAdjustmentDTO {
    @NotNull(message = "Quantity is required")
    @Min(value = 1, message = "Quantity must be at least 1")
    private Integer quantity;
    @NotNull(message = "Adjustment type is required")
    private StockAdjustmentType type;
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Reason must be empty or contain at least 3 words")
    private String reason;

    public static class StockAdjustmentDTOBuilder {
        private Integer quantity;
        private StockAdjustmentType type;
        private String reason;

        StockAdjustmentDTOBuilder() {
        }

        public StockAdjustmentDTO.StockAdjustmentDTOBuilder quantity(final Integer quantity) {
            this.quantity = quantity;
            return this;
        }

        public StockAdjustmentDTO.StockAdjustmentDTOBuilder type(final StockAdjustmentType type) {
            this.type = type;
            return this;
        }

        public StockAdjustmentDTO.StockAdjustmentDTOBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        public StockAdjustmentDTO build() {
            return new StockAdjustmentDTO(this.quantity, this.type, this.reason);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "StockAdjustmentDTO.StockAdjustmentDTOBuilder(quantity=" + this.quantity + ", type=" + this.type
                    + ", reason=" + this.reason + ")";
        }
    }

    public static StockAdjustmentDTO.StockAdjustmentDTOBuilder builder() {
        return new StockAdjustmentDTO.StockAdjustmentDTOBuilder();
    }

    public Integer getQuantity() {
        return this.quantity;
    }

    public StockAdjustmentType getType() {
        return this.type;
    }

    public String getReason() {
        return this.reason;
    }

    public void setQuantity(final Integer quantity) {
        this.quantity = quantity;
    }

    public void setType(final StockAdjustmentType type) {
        this.type = type;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public StockAdjustmentDTO() {
    }

    public StockAdjustmentDTO(final Integer quantity, final StockAdjustmentType type, final String reason) {
        this.quantity = quantity;
        this.type = type;
        this.reason = reason;
    }
}
