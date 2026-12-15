package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.Refund;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface RefundRepository extends JpaRepository<Refund, Long> {
    List<Refund> findAllByOrderByRefundDateDesc();
    List<Refund> findBySaleId(Long saleId);
}
