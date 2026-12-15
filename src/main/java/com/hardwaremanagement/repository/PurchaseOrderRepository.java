package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.PurchaseOrder;
import com.hardwaremanagement.model.enums.PurchaseOrderStatus;
import org.springframework.data.jpa.repository.EntityGraph;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface PurchaseOrderRepository extends JpaRepository<PurchaseOrder, Long> {
    List<PurchaseOrder> findByStatusOrderByOrderDateDesc(PurchaseOrderStatus status);

    @EntityGraph(attributePaths = {"items"})
    List<PurchaseOrder> findBySupplierIdOrderByOrderDateDesc(Long supplierId);

    @EntityGraph(attributePaths = {"items"})
    List<PurchaseOrder> findAllByOrderByOrderDateDesc();
    long countByStatus(PurchaseOrderStatus status);

    Optional<PurchaseOrder> findByOrderNumber(String orderNumber);
}
