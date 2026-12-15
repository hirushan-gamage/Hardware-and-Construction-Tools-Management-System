package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.Delivery;
import com.hardwaremanagement.model.enums.DeliveryStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface DeliveryRepository extends JpaRepository<Delivery, Long> {
    List<Delivery> findByStatus(DeliveryStatus status);
    List<Delivery> findAllByOrderByScheduledDateDesc();
    long countByStatus(DeliveryStatus status);
    List<Delivery> findByScheduledDateBetween(LocalDate from, LocalDate to);
    List<Delivery> findByScheduledDateBetweenAndStatus(LocalDate from, LocalDate to, DeliveryStatus status);
}
