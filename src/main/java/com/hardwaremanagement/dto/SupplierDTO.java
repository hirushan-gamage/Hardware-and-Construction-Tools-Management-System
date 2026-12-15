package com.hardwaremanagement.dto;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public class SupplierDTO {
    private Long id;
    @NotBlank(message = "Supplier name is required")
    @Size(max = 15, message = "Supplier name must be under 15 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Supplier name must contain at least one letter")
    private String name;

    @NotBlank(message = "Contact person name is required")
    @Size(max = 15, message = "Contact person name must be under 15 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Contact person name must contain at least one letter")
    private String contactPerson;

    @NotBlank(message = "Phone number is required")
    @Pattern(regexp = "^\\+94\\s\\d{2}\\s\\d{3}\\s\\d{4}$", message = "Phone must be in format +94 XX XXX XXXX")
    private String phone;

    @NotBlank(message = "Email is required")
    @Email(message = "Please provide a valid email")
    @Size(max = 50, message = "Email must be under 50 characters")
    private String email;

    @NotBlank(message = "Address is required")
    @Size(max = 100, message = "Address must be under 100 characters")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Address must contain at least one letter")
    private String address;

    @Size(max = 100, message = "Notes must be under 100 characters")
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Notes must be empty or contain at least 3 words")
    private String notes;

    private java.util.List<Long> productIds;

    public static class SupplierDTOBuilder {
        private Long id;
        private String name;
        private String contactPerson;
        private String phone;
        private String email;
        private String address;
        private String notes;
        private java.util.List<Long> productIds;

        SupplierDTOBuilder() {
        }

        public SupplierDTO.SupplierDTOBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder name(final String name) {
            this.name = name;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder contactPerson(final String contactPerson) {
            this.contactPerson = contactPerson;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder phone(final String phone) {
            this.phone = phone;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder email(final String email) {
            this.email = email;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder address(final String address) {
            this.address = address;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public SupplierDTO.SupplierDTOBuilder productIds(final java.util.List<Long> productIds) {
            this.productIds = productIds;
            return this;
        }

        public SupplierDTO build() {
            return new SupplierDTO(this.id, this.name, this.contactPerson, this.phone, this.email, this.address,
                    this.notes, this.productIds);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "SupplierDTO.SupplierDTOBuilder(id=" + this.id + ", name=" + this.name + ", contactPerson="
                    + this.contactPerson + ", phone=" + this.phone + ", email=" + this.email + ", address="
                    + this.address + ", notes=" + this.notes + ")";
        }
    }

    public static SupplierDTO.SupplierDTOBuilder builder() {
        return new SupplierDTO.SupplierDTOBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public String getName() {
        return this.name;
    }

    public String getContactPerson() {
        return this.contactPerson;
    }

    public String getPhone() {
        return this.phone;
    }

    public String getEmail() {
        return this.email;
    }

    public String getAddress() {
        return this.address;
    }

    public String getNotes() {
        return this.notes;
    }

    public java.util.List<Long> getProductIds() {
        return this.productIds;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setName(final String name) {
        this.name = name;
    }

    public void setContactPerson(final String contactPerson) {
        this.contactPerson = contactPerson;
    }

    public void setPhone(final String phone) {
        this.phone = phone;
    }

    public void setEmail(final String email) {
        this.email = email;
    }

    public void setAddress(final String address) {
        this.address = address;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public void setProductIds(final java.util.List<Long> productIds) {
        this.productIds = productIds;
    }

    public SupplierDTO() {
    }

    public SupplierDTO(final Long id, final String name, final String contactPerson, final String phone,
            final String email, final String address, final String notes, final java.util.List<Long> productIds) {
        this.id = id;
        this.name = name;
        this.contactPerson = contactPerson;
        this.phone = phone;
        this.email = email;
        this.address = address;
        this.notes = notes;
        this.productIds = productIds;
    }
}
