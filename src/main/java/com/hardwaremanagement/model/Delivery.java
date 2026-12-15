package com.hardwaremanagement.model;

import com.hardwaremanagement.model.base.BaseEntity;
import com.hardwaremanagement.model.enums.DeliveryStatus;
import jakarta.persistence.*;
import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "deliveries")
public class Delivery extends BaseEntity {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "sale_id", nullable = false)
    private Sale sale;

    private String deliveryPerson;

    @Column(length = 20)
    private String driverPhone;

    @Column(length = 10)
    private String driverLicenseNumber;

    @Column(length = 8)
    private String driverVehiclePlate;

    @Column(nullable = false)
    private String deliveryAddress;

    @Column(precision = 10, scale = 2)
    private BigDecimal distanceKm;

    @Column(precision = 10, scale = 2)
    private BigDecimal weightKg;

    @Column(nullable = false, precision = 12, scale = 2)
    private BigDecimal deliveryCharge;

    @Enumerated(EnumType.STRING)
    @Column(nullable = false)
    private DeliveryStatus status;

    @Column(nullable = false)
    private LocalDate scheduledDate;
    private LocalDate deliveredDate;

    @Column(columnDefinition = "TEXT")
    private String notes;

    private static DeliveryStatus $default$status() {
        return DeliveryStatus.PENDING;
    }


    public static class DeliveryBuilder {
        private Long id;
        private Sale sale;
        private String deliveryPerson;
        private String deliveryAddress;
        private BigDecimal distanceKm;
        private BigDecimal weightKg;
        private BigDecimal deliveryCharge;
        private boolean status$set;
        private DeliveryStatus status$value;
        private LocalDate scheduledDate;
        private LocalDate deliveredDate;
        private String notes;

        DeliveryBuilder() {
        }


        public Delivery.DeliveryBuilder id(final Long id) {
            this.id = id;
            return this;
        }


        public Delivery.DeliveryBuilder sale(final Sale sale) {
            this.sale = sale;
            return this;
        }


        public Delivery.DeliveryBuilder deliveryPerson(final String deliveryPerson) {
            this.deliveryPerson = deliveryPerson;
            return this;
        }


        public Delivery.DeliveryBuilder deliveryAddress(final String deliveryAddress) {
            this.deliveryAddress = deliveryAddress;
            return this;
        }


        public Delivery.DeliveryBuilder distanceKm(final BigDecimal distanceKm) {
            this.distanceKm = distanceKm;
            return this;
        }

        public Delivery.DeliveryBuilder weightKg(final BigDecimal weightKg) {
            this.weightKg = weightKg;
            return this;
        }


        public Delivery.DeliveryBuilder deliveryCharge(final BigDecimal deliveryCharge) {
            this.deliveryCharge = deliveryCharge;
            return this;
        }


        public Delivery.DeliveryBuilder status(final DeliveryStatus status) {
            this.status$value = status;
            status$set = true;
            return this;
        }

        public Delivery.DeliveryBuilder scheduledDate(final LocalDate scheduledDate) {
            this.scheduledDate = scheduledDate;
            return this;
        }


        public Delivery.DeliveryBuilder deliveredDate(final LocalDate deliveredDate) {
            this.deliveredDate = deliveredDate;
            return this;
        }


        public Delivery.DeliveryBuilder notes(final String notes) {
            this.notes = notes;
            return this;
        }

        public Delivery build() {
            DeliveryStatus status$value = this.status$value;
            if (!this.status$set) status$value = Delivery.$default$status();
            return new Delivery(this.id, this.sale, this.deliveryPerson, this.deliveryAddress, this.distanceKm, this.weightKg, this.deliveryCharge, status$value, this.scheduledDate, this.deliveredDate, this.notes);
        }

        @java.lang.Override
        public java.lang.String toString() {
            return "Delivery.DeliveryBuilder(id=" + this.id + ", sale=" + this.sale + ", deliveryPerson=" + this.deliveryPerson + ", deliveryAddress=" + this.deliveryAddress + ", distanceKm=" + this.distanceKm + ", weightKg=" + this.weightKg + ", deliveryCharge=" + this.deliveryCharge + ", status$value=" + this.status$value + ", scheduledDate=" + this.scheduledDate + ", deliveredDate=" + this.deliveredDate + ", notes=" + this.notes + ")";
        }
    }

    public static Delivery.DeliveryBuilder builder() {
        return new Delivery.DeliveryBuilder();
    }

    public Long getId() {
        return this.id;
    }

    public Sale getSale() {
        return this.sale;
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
        this.driverLicenseNumber = driverLicenseNumber;
    }

    public String getDriverVehiclePlate() {
        return driverVehiclePlate;
    }

    public void setDriverVehiclePlate(String driverVehiclePlate) {
        this.driverVehiclePlate = driverVehiclePlate;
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

    public BigDecimal getDeliveryCharge() {
        return this.deliveryCharge;
    }

    public DeliveryStatus getStatus() {
        return this.status;
    }

    public LocalDate getScheduledDate() {
        return this.scheduledDate;
    }

    public LocalDate getDeliveredDate() {
        return this.deliveredDate;
    }

    public String getNotes() {
        return this.notes;
    }

    public void setId(final Long id) {
        this.id = id;
    }

    public void setSale(final Sale sale) {
        this.sale = sale;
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

    public void setDeliveryCharge(final BigDecimal deliveryCharge) {
        this.deliveryCharge = deliveryCharge;
    }

    public void setStatus(final DeliveryStatus status) {
        this.status = status;
    }

    public void setScheduledDate(final LocalDate scheduledDate) {
        this.scheduledDate = scheduledDate;
    }

    public void setDeliveredDate(final LocalDate deliveredDate) {
        this.deliveredDate = deliveredDate;
    }

    public void setNotes(final String notes) {
        this.notes = notes;
    }

    public Delivery() {
        this.status = Delivery.$default$status();
    }

    public Delivery(final Long id, final Sale sale, final String deliveryPerson, final String deliveryAddress, final BigDecimal distanceKm, final BigDecimal weightKg, final BigDecimal deliveryCharge, final DeliveryStatus status, final LocalDate scheduledDate, final LocalDate deliveredDate, final String notes) {
        this.id = id;
        this.sale = sale;
        this.deliveryPerson = deliveryPerson;
        this.deliveryAddress = deliveryAddress;
        this.distanceKm = distanceKm;
        this.weightKg = weightKg;
        this.deliveryCharge = deliveryCharge;
        this.status = status;
        this.scheduledDate = scheduledDate;
        this.deliveredDate = deliveredDate;
        this.notes = notes;
    }
}
