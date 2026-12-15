package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.RefundDTO;
import com.hardwaremanagement.model.*;
import com.hardwaremanagement.repository.ProductRepository;
import com.hardwaremanagement.repository.RefundRepository;
import com.hardwaremanagement.repository.SaleRepository;
import com.hardwaremanagement.util.SaleNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

@Service
public class RefundService {

    private static final Logger log = LoggerFactory.getLogger(RefundService.class);

    private final RefundRepository refundRepository;
    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;

    public RefundService(RefundRepository refundRepository, SaleRepository saleRepository,
                         ProductRepository productRepository) {
        this.refundRepository = refundRepository;
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public Refund processRefund(Long saleId, RefundDTO dto, String adminUsername) {
        Sale sale = saleRepository.findById(saleId)
                .orElseThrow(() -> new SaleNotFoundException("Sale not found: " + saleId));

        Refund refund = Refund.builder()
                .sale(sale)
                .refundDate(LocalDateTime.now())
                .reason(dto.getReason())
                .processedBy(adminUsername)
                .build();

        BigDecimal refundAmount = BigDecimal.ZERO;
        List<RefundItem> refundItems = new ArrayList<>();

        for (RefundDTO.RefundItemDTO itemDTO : dto.getItems()) {
            if (itemDTO.getQuantity() == null || itemDTO.getQuantity() <= 0) continue;

            Product product = productRepository.findById(itemDTO.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + itemDTO.getProductId()));

 
            SaleItem saleItem = sale.getItems().stream()
                    .filter(si -> si.getProduct().getId().equals(itemDTO.getProductId()))
                    .findFirst()
                    .orElseThrow(() -> new RuntimeException("Product not found in original sale"));

            RefundItem refundItem = RefundItem.builder()
                    .refund(refund)
                    .product(product)
                    .productName(product.getName())
                    .quantity(itemDTO.getQuantity())
                    .unitPrice(saleItem.getUnitPrice())
                    .build();
            refundItems.add(refundItem);

  
            product.setQuantity(product.getQuantity() + itemDTO.getQuantity());
            productRepository.save(product);

            refundAmount = refundAmount.add(saleItem.getUnitPrice().multiply(BigDecimal.valueOf(itemDTO.getQuantity())));
        }

        refund.setItems(refundItems);
        refund.setRefundAmount(refundAmount);

        if (refundItems.isEmpty() || refundAmount.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Refund must include at least one item with quantity greater than 0");
        }

        log.info("Refund processed for sale {} by {}: Rs. {}", saleId, adminUsername, refundAmount);
        return refundRepository.save(refund);
    }

    public List<Refund> findAll() {
        return refundRepository.findAllByOrderByRefundDateDesc();
    }

    public Refund findById(Long id) {
        return refundRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Refund not found: " + id));
    }

    public boolean hasRefunds(Long saleId) {
        return !refundRepository.findBySaleId(saleId).isEmpty();
    }
}
