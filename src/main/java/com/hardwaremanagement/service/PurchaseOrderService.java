package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.PurchaseOrderDTO;
import com.hardwaremanagement.model.*;
import com.hardwaremanagement.model.enums.PaymentStatus;
import com.hardwaremanagement.model.enums.PurchaseOrderStatus;
import com.hardwaremanagement.model.enums.StockAdjustmentType;
import com.hardwaremanagement.repository.*;
import com.hardwaremanagement.util.SupplierNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.List;

@Service
public class PurchaseOrderService {

    private static final Logger log = LoggerFactory.getLogger(PurchaseOrderService.class);

    private final PurchaseOrderRepository purchaseOrderRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final StockAdjustmentRepository stockAdjustmentRepository;

    public PurchaseOrderService(PurchaseOrderRepository purchaseOrderRepository,
                                 SupplierRepository supplierRepository,
                                 ProductRepository productRepository,
                                 StockAdjustmentRepository stockAdjustmentRepository) {
        this.purchaseOrderRepository = purchaseOrderRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.stockAdjustmentRepository = stockAdjustmentRepository;
    }

    @Transactional
    public PurchaseOrder createOrder(PurchaseOrderDTO dto) {
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new SupplierNotFoundException("Supplier not found: " + dto.getSupplierId()));

        String orderNumber = generateOrderNumber();

        PurchaseOrder order = PurchaseOrder.builder()
                .orderNumber(orderNumber)
                .supplier(supplier)
                .orderDate(LocalDateTime.now())
                .status(PurchaseOrderStatus.PENDING)
                .notes(dto.getNotes())
                .build();

        BigDecimal totalAmount = BigDecimal.ZERO;
        List<PurchaseOrderItem> items = new ArrayList<>();

        int validItemsCount = 0;
        for (PurchaseOrderDTO.PurchaseOrderItemDTO itemDTO : dto.getItems()) {
            boolean hasProduct = itemDTO.getProductId() != null;
            boolean hasQuantity = itemDTO.getQuantityOrdered() != null && itemDTO.getQuantityOrdered() > 0;

            if (!hasProduct && !hasQuantity) continue; 

            if (!hasProduct || !hasQuantity) {
                throw new RuntimeException("Both product and valid quantity (at least 1) are required for all selected items.");
            }

            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemDTO.getProductId()));

            BigDecimal unitCost = itemDTO.getUnitCost() != null ? itemDTO.getUnitCost() : product.getCostPrice();
            BigDecimal lineTotal = unitCost.multiply(BigDecimal.valueOf(itemDTO.getQuantityOrdered()));

            PurchaseOrderItem item = PurchaseOrderItem.builder()
                    .purchaseOrder(order)
                    .product(product)
                    .productName(product.getName())
                    .quantityOrdered(itemDTO.getQuantityOrdered())
                    .quantityReceived(0)
                    .unitCost(unitCost)
                    .lineTotal(lineTotal)
                    .build();
            items.add(item);
            totalAmount = totalAmount.add(lineTotal);
            validItemsCount++;
        }

        if (validItemsCount == 0) {
            throw new RuntimeException("At least one product must be selected with a quantity of 1 or more.");
        }

        order.setItems(items);
        order.setTotalAmount(totalAmount);

        log.info("Created purchase order: {} for supplier: {}", orderNumber, supplier.getName());
        return purchaseOrderRepository.save(order);
    }

    @Transactional
    public PurchaseOrder receiveOrder(Long orderId) {
        PurchaseOrder order = purchaseOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + orderId));

        order.setStatus(PurchaseOrderStatus.RECEIVED);
        order.setReceivedDate(LocalDateTime.now());

        for (PurchaseOrderItem item : order.getItems()) {
            int received = item.getQuantityOrdered(); 
            item.setQuantityReceived(received);

            Product product = item.getProduct();
            product.setQuantity(product.getQuantity() + received);
            productRepository.save(product);

            StockAdjustment adjustment = StockAdjustment.builder()
                    .product(product)
                    .quantityChanged(received)
                    .type(StockAdjustmentType.RESTOCK)
                    .reason("Purchase Order: " + order.getOrderNumber())
                    .adjustedBy("SYSTEM")
                    .adjustedAt(LocalDateTime.now())
                    .build();
            stockAdjustmentRepository.save(adjustment);
        }

        log.info("Received purchase order: {}", order.getOrderNumber());
        return purchaseOrderRepository.save(order);
    }

    @Transactional
    public PurchaseOrder cancelOrder(Long orderId) {
        PurchaseOrder order = purchaseOrderRepository.findById(orderId)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + orderId));
        order.setStatus(PurchaseOrderStatus.CANCELLED);
        log.info("Cancelled purchase order: {}", order.getOrderNumber());
        return purchaseOrderRepository.save(order);
    }

    public List<PurchaseOrder> findAll() {
        return purchaseOrderRepository.findAllByOrderByOrderDateDesc();
    }

    public List<PurchaseOrder> findByStatus(PurchaseOrderStatus status) {
        return purchaseOrderRepository.findByStatusOrderByOrderDateDesc(status);
    }

    public List<PurchaseOrder> findBySupplierId(Long supplierId) {
        return purchaseOrderRepository.findBySupplierIdOrderByOrderDateDesc(supplierId);
    }

    public PurchaseOrder findById(Long id) {
        return purchaseOrderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Purchase order not found: " + id));
    }

    public long countPending() {
        return purchaseOrderRepository.countByStatus(PurchaseOrderStatus.PENDING);
    }

    @Transactional
    public void updatePaymentStatus(Long id, PaymentStatus status) {
        PurchaseOrder order = findById(id);
        order.setPaymentStatus(status);
        purchaseOrderRepository.save(order);
        log.info("Updated payment status for purchase order {}: {}", order.getOrderNumber(), status);
    }

    private String generateOrderNumber() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        long count = purchaseOrderRepository.count();
        return String.format("PO-%s-%04d", dateStr, count + 1);
    }
}
