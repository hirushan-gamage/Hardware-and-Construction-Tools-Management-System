package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.StockAdjustmentDTO;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.StockAdjustment;
import com.hardwaremanagement.model.enums.StockAdjustmentType;
import com.hardwaremanagement.repository.ProductRepository;
import com.hardwaremanagement.repository.StockAdjustmentRepository;
import com.hardwaremanagement.util.ProductNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;

@Service
public class StockAdjustmentService {

    private static final Logger log = LoggerFactory.getLogger(StockAdjustmentService.class);

    private final StockAdjustmentRepository stockAdjustmentRepository;
    private final ProductRepository productRepository;

    public StockAdjustmentService(StockAdjustmentRepository stockAdjustmentRepository,
                                   ProductRepository productRepository) {
        this.stockAdjustmentRepository = stockAdjustmentRepository;
        this.productRepository = productRepository;
    }

    @Transactional
    public StockAdjustment applyAdjustment(Long productId, StockAdjustmentDTO dto, String username) {
        Product product = productRepository.findById(productId)
                .orElseThrow(() -> new ProductNotFoundException("Product not found: " + productId));

        if (dto.getType() == StockAdjustmentType.DAMAGE) {
            int newQty = product.getQuantity() - dto.getQuantity();
            if (newQty < 0) newQty = 0;
            product.setQuantity(newQty);
        } else {
            product.setQuantity(product.getQuantity() + dto.getQuantity());
        }

        productRepository.save(product);

        StockAdjustment adjustment = StockAdjustment.builder()
                .product(product)
                .quantityChanged(dto.getQuantity())
                .type(dto.getType())
                .reason(dto.getReason())
                .adjustedBy(username)
                .adjustedAt(LocalDateTime.now())
                .build();

        log.info("Stock adjustment: {} {} units of {} by {}", dto.getType(), dto.getQuantity(),
                product.getName(), username);
        return stockAdjustmentRepository.save(adjustment);
    }

    public List<StockAdjustment> findByProduct(Long productId) {
        return stockAdjustmentRepository.findByProductIdOrderByAdjustedAtDesc(productId);
    }
}
