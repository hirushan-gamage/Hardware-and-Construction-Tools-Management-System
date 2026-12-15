package com.hardwaremanagement.dto;

import jakarta.validation.constraints.AssertTrue;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import java.util.ArrayList;
import java.util.List;

public class RefundDTO {
    @NotBlank(message = "Reason is required")
    @Pattern(regexp = "^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Reason must contain at least 3 words")
    private String reason;
    private List<RefundItemDTO> items;

    @AssertTrue(message = "At least one item must have a refund quantity greater than 0")
    public boolean isAtLeastOneValidItem() {
        if (items == null || items.isEmpty()) {
            return false;
        }
        return items.stream().anyMatch(item -> item.getQuantity() != null && item.getQuantity() > 0);
    }

    public static class RefundItemDTO {
        private Long productId;
        @Min(value = 1, message = "Refund quantity must be greater than 0")
        private Integer quantity;

        public static class RefundItemDTOBuilder {
            private Long productId;
            private Integer quantity;

            RefundItemDTOBuilder() {
            }

            public RefundDTO.RefundItemDTO.RefundItemDTOBuilder productId(final Long productId) {
                this.productId = productId;
                return this;
            }

            public RefundDTO.RefundItemDTO.RefundItemDTOBuilder quantity(final Integer quantity) {
                this.quantity = quantity;
                return this;
            }

            public RefundDTO.RefundItemDTO build() {
                return new RefundDTO.RefundItemDTO(this.productId, this.quantity);
            }

            @java.lang.Override
            public java.lang.String toString() {
                return "RefundDTO.RefundItemDTO.RefundItemDTOBuilder(productId=" + this.productId + ", quantity="
                        + this.quantity + ")";
            }
        }

        public static RefundDTO.RefundItemDTO.RefundItemDTOBuilder builder() {
            return new RefundDTO.RefundItemDTO.RefundItemDTOBuilder();
        }

        public Long getProductId() {
            return this.productId;
        }

        public Integer getQuantity() {
            return this.quantity;
        }

        public void setProductId(final Long productId) {
            this.productId = productId;
        }

        public void setQuantity(final Integer quantity) {
            this.quantity = quantity;
        }

        public RefundItemDTO() {
        }

        public RefundItemDTO(final Long productId, final Integer quantity) {
            this.productId = productId;
            this.quantity = quantity;
        }
    }

    private static List<RefundItemDTO> $default$items() {
        return new ArrayList<>();
    }

    public static class RefundDTOBuilder {
        private String reason;
        private boolean items$set;
        private List<RefundItemDTO> items$value;

        RefundDTOBuilder() {
        }

        public RefundDTO.RefundDTOBuilder reason(final String reason) {
            this.reason = reason;
            return this;
        }

        public RefundDTO.RefundDTOBuilder items(final List<RefundItemDTO> items) {
            this.items$value = items;
            items$set = true;
            return this;
        }

        public RefundDTO build() {
            List<RefundItemDTO> items$value = this.items$value;
            if (!this.items$set)
                items$value = RefundDTO.$default$items();
            return new RefundDTO(this.reason, items$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "RefundDTO.RefundDTOBuilder(reason=" + this.reason + ", items$value=" + this.items$value + ")";
        }
    }

    public static RefundDTO.RefundDTOBuilder builder() {
        return new RefundDTO.RefundDTOBuilder();
    }

    public String getReason() {
        return this.reason;
    }

    public List<RefundItemDTO> getItems() {
        return this.items;
    }

    public void setReason(final String reason) {
        this.reason = reason;
    }

    public void setItems(final List<RefundItemDTO> items) {
        this.items = items;
    }

    public RefundDTO() {
        this.items = RefundDTO.$default$items();
    }

    public RefundDTO(final String reason, final List<RefundItemDTO> items) {
        this.reason = reason;
        this.items = items;
    }
}
