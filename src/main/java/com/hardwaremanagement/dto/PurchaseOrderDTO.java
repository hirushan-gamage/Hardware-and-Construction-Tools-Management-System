package com.hardwaremanagement.dto;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;

public class PurchaseOrderDTO {
    private Long id;
    @NotNull(message = "Supplier is required")
    private Long supplierId;
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Notes must be empty or contain at least 3 words")
    private String notes;
    @jakarta.validation.Valid
    private List<PurchaseOrderItemDTO> items;


    public static class PurchaseOrderItemDTO {
        private Long productId;
        private Integer quantityOrdered;
        private Integer quantityReceived;
        private BigDecimal unitCost;

        public static class PurchaseOrderItemDTOBuilder {
            private Long productId;
            private Integer quantityOrdered;
            private Integer quantityReceived;
            private BigDecimal unitCost;

            PurchaseOrderItemDTOBuilder() {
            }

            public PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder productId(final Long productId) {
                this.productId = productId;
                return this;
            }

            public PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder quantityOrdered(
                    final Integer quantityOrdered) {
                this.quantityOrdered = quantityOrdered;
                return this;
            }

            public PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder quantityReceived(
                    final Integer quantityReceived) {
                this.quantityReceived = quantityReceived;
                return this;
            }

            public PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder unitCost(
                    final BigDecimal unitCost) {
                this.unitCost = unitCost;
                return this;
            }

            public PurchaseOrderDTO.PurchaseOrderItemDTO build() {
                return new PurchaseOrderDTO.PurchaseOrderItemDTO(this.productId, this.quantityOrdered,
                        this.quantityReceived, this.unitCost);
            }

            @java.lang.Override
            public java.lang.String toString() {
                return "PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder(productId=" + this.productId
                        + ", quantityOrdered=" + this.quantityOrdered + ", quantityReceived=" + this.quantityReceived
                        + ", unitCost=" + this.unitCost + ")";
            }
        }

        public static PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder builder() {
            return new PurchaseOrderDTO.PurchaseOrderItemDTO.PurchaseOrderItemDTOBuilder();
        }

        public Long getProductId() {
            return this.productId;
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

        public void setProductId(final Long productId) {
            this.productId = productId;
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

        public PurchaseOrderItemDTO() {
        }

        public PurchaseOrderItemDTO(final Long productId, final Integer quantityOrdered, final Integer quantityReceived,
                final BigDecimal unitCost) {
            this.productId = productId;
            this.quantityOrdered = quantityOrdered;
            this.quantityReceived = quantityReceived;
            this.unitCost = unitCost;
        }
    }

    private static List<PurchaseOrderItemDTO> $default$items() {
        return new ArrayList<>();
    }

    public static class PurchaseOrderDTOBuilder {
        private Long id;
        private Long supplierId;
        private String notes;
        private boolean items$set;
        private List<PurchaseOrderItemDTO> items$value;

        PurchaseOrderDTOBuilder() {
        }

        /**
         * @return {@code this}.
         */
        public PurchaseOrderDTO.PurchaseOrderDTOBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PurchaseOrderDTO.PurchaseOrderDTOBuilder supplierId(final Long supplierId) {
            this.supplierId = supplierId;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PurchaseOrderDTO.PurchaseOrderDTOBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        /**
         * @return {@code this}.
         */
        public PurchaseOrderDTO.PurchaseOrderDTOBuilder items(final List<PurchaseOrderItemDTO> items) {
            this.items$value = items;
            items$set = true;
            return this;
        }

        public PurchaseOrderDTO build() {
            List<PurchaseOrderItemDTO> items$value = this.items$value;
            if (!this.items$set)
                items$value = PurchaseOrderDTO.$default$items();
            return new PurchaseOrderDTO(this.id, this.supplierId, this.notes, items$value);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "PurchaseOrderDTO.PurchaseOrderDTOBuilder(id=" + this.id + ", supplierId=" + this.supplierId
                    + ", notes=" + this.notes + ", items$value=" + this.items$value + ")";
        }
    }

    public static PurchaseOrderDTO.PurchaseOrderDTOBuilder builder() {
        return new PurchaseOrderDTO.PurchaseOrderDTOBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Long getSupplierId() {
        return this.supplierId;
    }

    public String getNotes() {
        return this.notes;
    }

    public List<PurchaseOrderItemDTO> getItems() {
        return this.items;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSupplierId(final Long supplierId) {
        this.supplierId = supplierId;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public void setItems(final List<PurchaseOrderItemDTO> items) {
        this.items = items;
    }

    public PurchaseOrderDTO() {
        this.items = PurchaseOrderDTO.$default$items();
    }

    public PurchaseOrderDTO(final Long id, final Long supplierId, final String notes,
            final List<PurchaseOrderItemDTO> items) {
        this.id = id;
        this.supplierId = supplierId;
        this.notes = notes;
        this.items = items;
    }
}
