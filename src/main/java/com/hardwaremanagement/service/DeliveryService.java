package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.DeliveryDTO;
import com.hardwaremanagement.model.Delivery;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.model.enums.DeliveryStatus;
import com.hardwaremanagement.repository.DeliveryRepository;
import com.hardwaremanagement.repository.SaleRepository;
import com.hardwaremanagement.util.DeliveryNotFoundException;
import com.hardwaremanagement.util.SaleNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class DeliveryService {

    private static final Logger log = LoggerFactory.getLogger(DeliveryService.class);

    private static final BigDecimal BASE_CHARGE = new BigDecimal("500.00");
    private static final BigDecimal PER_KM_RATE = new BigDecimal("50.00");
    private static final BigDecimal PER_KG_RATE = new BigDecimal("20.00");

    private final DeliveryRepository deliveryRepository;
    private final SaleRepository saleRepository;
    private final EmailService emailService;

    public DeliveryService(DeliveryRepository deliveryRepository, SaleRepository saleRepository, EmailService emailService) {
        this.deliveryRepository = deliveryRepository;
        this.saleRepository = saleRepository;
        this.emailService = emailService;
    }

    @Transactional
    public Delivery save(DeliveryDTO dto) {
        Sale sale = saleRepository.findById(dto.getSaleId())
                .orElseThrow(() -> new SaleNotFoundException("Sale not found: " + dto.getSaleId()));

        BigDecimal deliveryCharge = calculateCharge(dto.getDistanceKm(), dto.getWeightKg());

        Delivery delivery;
        if (dto.getId() != null) {
            delivery = deliveryRepository.findById(dto.getId())
                    .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found: " + dto.getId()));
        } else {
            delivery = new Delivery();
            delivery.setStatus(DeliveryStatus.PENDING);
        }

        delivery.setSale(sale);
        delivery.setDeliveryPerson(dto.getDeliveryPerson() != null ? dto.getDeliveryPerson().trim() : null);
        delivery.setDriverPhone(normalizePhone(dto.getDriverPhone()));
        delivery.setDriverLicenseNumber(dto.getDriverLicenseNumber());
        delivery.setDriverVehiclePlate(dto.getDriverVehiclePlate());
        delivery.setDeliveryAddress(dto.getDeliveryAddress());
        delivery.setDistanceKm(dto.getDistanceKm());
        delivery.setWeightKg(dto.getWeightKg());
        delivery.setDeliveryCharge(deliveryCharge);
        delivery.setScheduledDate(dto.getScheduledDate());
        delivery.setNotes(dto.getNotes());

        log.info("Saving delivery for sale: {} charge: Rs. {}", sale.getReceiptNumber(), deliveryCharge);
        Delivery savedDelivery = deliveryRepository.save(delivery);
        
        // Notify customer for new deliveries
        if (dto.getId() == null) {
            emailService.sendDeliveryStatusEmail(savedDelivery);
        }
        
        return savedDelivery;
    }

    @Transactional
    public Delivery updateStatus(Long id, DeliveryStatus status) {
        Delivery delivery = findById(id);
        delivery.setStatus(status);
        if (status == DeliveryStatus.DELIVERED) {
            delivery.setDeliveredDate(LocalDate.now());
        }
        log.info("Updated delivery {} status to {}", id, status);
        Delivery updatedDelivery = deliveryRepository.save(delivery);
        
        // Notify customer of status update
        emailService.sendDeliveryStatusEmail(updatedDelivery);
        
        return updatedDelivery;
    }

    public List<Delivery> findAll() {
        return deliveryRepository.findAllByOrderByScheduledDateDesc();
    }

    public Delivery findById(Long id) {
        return deliveryRepository.findById(id)
                .orElseThrow(() -> new DeliveryNotFoundException("Delivery not found: " + id));
    }

    public List<Delivery> findByStatus(DeliveryStatus status) {
        return deliveryRepository.findByStatus(status);
    }

    public BigDecimal calculateCharge(BigDecimal distanceKm, BigDecimal weightKg) {
        BigDecimal charge = BASE_CHARGE;
        if (distanceKm != null) {
            charge = charge.add(distanceKm.multiply(PER_KM_RATE));
        }
        if (weightKg != null) {
            charge = charge.add(weightKg.multiply(PER_KG_RATE));
        }
        return charge.setScale(2, RoundingMode.HALF_UP);
    }

    public long countPending() {
        return deliveryRepository.countByStatus(DeliveryStatus.PENDING);
    }

    private static String normalizePhone(String phone) {
        if (phone == null) {
            return null;
        }
        return phone.replaceAll("\\s+", " ").trim();
    }

    public Map<String, Object> getDeliveryReport(LocalDate from, LocalDate to) {
        List<Delivery> deliveries = deliveryRepository.findByScheduledDateBetween(from, to);
        Map<String, Object> report = new HashMap<>();

        BigDecimal totalCharges = deliveries.stream()
                .map(Delivery::getDeliveryCharge)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long deliveredCount = deliveries.stream()
                .filter(d -> d.getStatus() == DeliveryStatus.DELIVERED)
                .count();

        report.put("deliveries", deliveries);
        report.put("totalDeliveries", deliveries.size());
        report.put("deliveredCount", deliveredCount);
        report.put("totalCharges", totalCharges);
        report.put("from", from);
        report.put("to", to);

        return report;
    }
}
