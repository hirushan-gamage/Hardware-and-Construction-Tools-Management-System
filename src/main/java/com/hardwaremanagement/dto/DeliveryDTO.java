package com.hardwaremanagement.dto;

import com.hardwaremanagement.util.DriverDetailsFormat;
import jakarta.validation.constraints.DecimalMin;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;
import java.math.BigDecimal;
import java.time.LocalDate;

public class DeliveryDTO {
    private Long id;
    @NotNull(message = "Sale is required")
    private Long saleId;
    @NotBlank(message = "Driver full name is required")
    @Size(min = 2, max = 80, message = "Driver name must be between 2 and 80 characters")
    @Pattern(regexp = "^[a-zA-Z][a-zA-Z\\s'.-]*$", message = "Driver name must start with a letter and contain only letters, spaces, hyphen, apostrophe, or period")
    private String deliveryPerson;

    @NotBlank(message = "Driver phone is required")
    @Pattern(regexp = "^\\+94\\s?\\d{2}\\s?\\d{3}\\s?\\d{4}$", message = "Phone must be +94 followed by 9 digits (spaces optional)")
    private String driverPhone;

    @NotBlank(message = "Driver license number is required")
    @Pattern(regexp = "^\\d{10}$", message = "License number must be exactly 10 digits")
    private String driverLicenseNumber;

    @NotBlank(message = "Vehicle plate / number is required")
    @Pattern(regexp = "^[A-Z]{2,3}-[0-9]{4}$", message = "Vehicle plate must be like AB-1234 or ABC-1234")
    private String driverVehiclePlate;
    @NotBlank(message = "Delivery address is required")
    @Pattern(regexp = "^.*[a-zA-Z].*$", message = "Delivery address must contain at least one letter")
    private String deliveryAddress;
    @DecimalMin(value = "0", message = "Distance cannot be negative")
    private BigDecimal distanceKm;
    @DecimalMin(value = "0", message = "Weight cannot be negative")
    private BigDecimal weightKg;
    @NotNull(message = "Scheduled date is required")
    private LocalDate scheduledDate;
    @Pattern(regexp = "^$|^\\s*\\S+(?:\\s+\\S+){2,}\\s*$", message = "Notes must be empty or contain at least 3 words")
    private String notes;

    public static class DeliveryDTOBuilder {
        private Long id;
        private Long saleId;
        private String deliveryPerson;
        private String driverPhone;
        private String driverLicenseNumber;
        private String driverVehiclePlate;
        private String deliveryAddress;
        private BigDecimal distanceKm;
        private BigDecimal weightKg;
        private LocalDate scheduledDate;
        private String notes;

        DeliveryDTOBuilder() {
        }

        public DeliveryDTO.DeliveryDTOBuilder id(final Long id) {
            this.id = id;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder saleId(final Long saleId) {
            this.saleId = saleId;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder deliveryPerson(final String deliveryPerson) {
            this.deliveryPerson = deliveryPerson;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder driverPhone(final String driverPhone) {
            this.driverPhone = driverPhone;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder driverLicenseNumber(final String driverLicenseNumber) {
            this.driverLicenseNumber = driverLicenseNumber;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder driverVehiclePlate(final String driverVehiclePlate) {
            this.driverVehiclePlate = driverVehiclePlate;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder deliveryAddress(final String deliveryAddress) {
            this.deliveryAddress = deliveryAddress;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder distanceKm(final BigDecimal distanceKm) {
            this.distanceKm = distanceKm;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder weightKg(final BigDecimal weightKg) {
            this.weightKg = weightKg;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder scheduledDate(final LocalDate scheduledDate) {
            this.scheduledDate = scheduledDate;
            return this;
        }

        public DeliveryDTO.DeliveryDTOBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public DeliveryDTO build() {
            return new DeliveryDTO(this.id, this.saleId, this.deliveryPerson, this.driverPhone, this.driverLicenseNumber,
                    this.driverVehiclePlate, this.deliveryAddress, this.distanceKm,
                    this.weightKg, this.scheduledDate, this.notes);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "DeliveryDTO.DeliveryDTOBuilder(id=" + this.id + ", saleId=" + this.saleId + ", deliveryPerson="
                    + this.deliveryPerson + ", driverPhone=" + this.driverPhone + ", deliveryAddress=" + this.deliveryAddress + ", distanceKm="
                    + this.distanceKm + ", weightKg=" + this.weightKg + ", scheduledDate=" + this.scheduledDate
                    + ", notes=" + this.notes + ")";
        }
    }

    public static DeliveryDTO.DeliveryDTOBuilder builder() {
        return new DeliveryDTO.DeliveryDTOBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Long getSaleId() {
        return this.saleId;
    }

    public String getDeliveryPerson() {
        return this.deliveryPerson;
    }

    public String getDriverPhone() {
        return driverPhone;
    }

    public void setDriverPhone(String driverPhone) {
        this.driverPhone = driverPhone;
    }

    public String getDriverLicenseNumber() {
        return driverLicenseNumber;
    }

    public void setDriverLicenseNumber(String driverLicenseNumber) {
        this.driverLicenseNumber = DriverDetailsFormat.normalizeLicenseNumber(driverLicenseNumber);
    }

    public String getDriverVehiclePlate() {
        return driverVehiclePlate;
    }

    public void setDriverVehiclePlate(String driverVehiclePlate) {
        this.driverVehiclePlate = DriverDetailsFormat.normalizeVehiclePlate(driverVehiclePlate);
    }

    public String getDeliveryAddress() {
        return this.deliveryAddress;
    }

    public BigDecimal getDistanceKm() {
        return this.distanceKm;
    }

    public BigDecimal getWeightKg() {
        return this.weightKg;
    }

    public LocalDate getScheduledDate() {
        return this.scheduledDate;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSaleId(final Long saleId) {
        this.saleId = saleId;
    }

    public void setDeliveryPerson(final String deliveryPerson) {
        this.deliveryPerson = deliveryPerson;
    }

    public void setDeliveryAddress(final String deliveryAddress) {
        this.deliveryAddress = deliveryAddress;
    }

    public void setDistanceKm(final BigDecimal distanceKm) {
        this.distanceKm = distanceKm;
    }

    public void setWeightKg(final BigDecimal weightKg) {
        this.weightKg = weightKg;
    }

    public void setScheduledDate(final LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public DeliveryDTO() {
    }

    public DeliveryDTO(final Long id, final Long saleId, final String deliveryPerson, final String driverPhone,
            final String driverLicenseNumber, final String driverVehiclePlate, final String deliveryAddress,
            final BigDecimal distanceKm, final BigDecimal weightKg, final LocalDate scheduledDate, final String notes) {
        this.id = id;
        this.saleId = saleId;
        this.deliveryPerson = deliveryPerson;
        this.driverPhone = driverPhone;
        this.driverLicenseNumber = driverLicenseNumber;
        this.driverVehiclePlate = driverVehiclePlate;
        this.deliveryAddress = deliveryAddress;
        this.distanceKm = distanceKm;
        this.weightKg = weightKg;
        this.scheduledDate = scheduledDate;
        this.notes = notes;
    }
}
