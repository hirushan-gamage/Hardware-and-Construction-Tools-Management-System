package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.CartItem;
import com.hardwaremanagement.dto.CheckoutDTO;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.model.SaleItem;
import com.hardwaremanagement.repository.ProductRepository;
import com.hardwaremanagement.repository.SaleRepository;
import com.hardwaremanagement.util.InsufficientStockException;
import com.hardwaremanagement.util.SaleNotFoundException;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.*;

@Service
public class SaleService {

    private static final Logger log = LoggerFactory.getLogger(SaleService.class);

    private final SaleRepository saleRepository;
    private final ProductRepository productRepository;
    private final CartService cartService;
    private final EmailService emailService;

    public SaleService(SaleRepository saleRepository, ProductRepository productRepository,
                       CartService cartService, EmailService emailService) {
        this.saleRepository = saleRepository;
        this.productRepository = productRepository;
        this.cartService = cartService;
        this.emailService = emailService;
    }

    @Transactional
    public String checkout(HttpSession session, CheckoutDTO checkoutDTO, String staffUsername) {
        Map<Long, CartItem> cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            throw new RuntimeException("Cart is empty");
        }

        for (CartItem cartItem : cart.values()) {
            Product product = productRepository.findById(cartItem.getProductId())
                    .orElseThrow(() -> new RuntimeException("Product not found: " + cartItem.getProductId()));
            if (product.getQuantity() < cartItem.getQuantity()) {
                throw new InsufficientStockException(
                        "Insufficient stock for " + product.getName() +
                        ". Available: " + product.getQuantity() + ", Requested: " + cartItem.getQuantity());
            }
        }

        String receiptNumber = generateReceiptNumber();

        Sale sale = Sale.builder()
                .receiptNumber(receiptNumber)
                .saleDate(LocalDateTime.now())
                .staffUsername(staffUsername)
                .customerEmail(checkoutDTO.getCustomerEmail())
                .customerName(checkoutDTO.getCustomerName())
                .discountPercent(checkoutDTO.getDiscountPercent() != null ? checkoutDTO.getDiscountPercent() : BigDecimal.ZERO)
                .build();

        BigDecimal subtotal = BigDecimal.ZERO;
        List<SaleItem> saleItems = new ArrayList<>();

        for (CartItem cartItem : cart.values()) {
            Product product = productRepository.findById(cartItem.getProductId()).get();

            SaleItem saleItem = SaleItem.builder()
                    .sale(sale)
                    .product(product)
                    .productName(product.getName())
                    .quantity(cartItem.getQuantity())
                    .unitPrice(cartItem.getUnitPrice())
                    .lineTotal(cartItem.getLineTotal())
                    .build();
            saleItems.add(saleItem);
            subtotal = subtotal.add(cartItem.getLineTotal());

            product.setQuantity(product.getQuantity() - cartItem.getQuantity());
            productRepository.save(product);
        }

        sale.setItems(saleItems);
        sale.setSubtotal(subtotal);

        BigDecimal discount = sale.getDiscountPercent().divide(BigDecimal.valueOf(100), 4, RoundingMode.HALF_UP);
        BigDecimal totalAmount = subtotal.multiply(BigDecimal.ONE.subtract(discount)).setScale(2, RoundingMode.HALF_UP);
        sale.setTotalAmount(totalAmount);

        BigDecimal paid = checkoutDTO.getAmountPaid().setScale(2, RoundingMode.HALF_UP);
        if (paid.compareTo(totalAmount) < 0) {
            throw new IllegalArgumentException(
                    "Amount paid (Rs. " + paid + ") is less than total due (Rs. " + totalAmount + ")");
        }
        sale.setAmountPaid(paid);

        saleRepository.save(sale);

        if (checkoutDTO.getCustomerEmail() != null && !checkoutDTO.getCustomerEmail().isBlank()) {
            try {
                emailService.sendReceiptEmail(checkoutDTO.getCustomerEmail(), sale);
            } catch (Exception e) {
                log.error("Failed to send receipt email: {}", e.getMessage());
            }
        }

        cartService.clearCart(session);

        log.info("Checkout complete. Receipt: {}, Total: {}", receiptNumber, totalAmount);
        return receiptNumber;
    }

    public Sale findByReceiptNumber(String receiptNumber) {
        return saleRepository.findByReceiptNumber(receiptNumber)
                .orElseThrow(() -> new SaleNotFoundException("Sale not found: " + receiptNumber));
    }

    public Sale findById(Long id) {
        return saleRepository.findById(id)
                .orElseThrow(() -> new SaleNotFoundException("Sale not found: " + id));
    }

    public Page<Sale> findAll(Pageable pageable) {
        return saleRepository.findAllByOrderBySaleDateDesc(pageable);
    }

    public BigDecimal getTodayTotal() {
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        return saleRepository.getTodayTotal(startOfDay, endOfDay);
    }

    public List<Sale> getSalesBetween(LocalDate from, LocalDate to) {
        return saleRepository.findBySaleDateBetween(
                from.atStartOfDay(),
                to.atTime(LocalTime.MAX));
    }

    public Map<String, Object> getSalesSummary(LocalDate from, LocalDate to, String groupBy) {
        List<Sale> sales = getSalesBetween(from, to);
        Map<String, Object> summary = new HashMap<>();

        BigDecimal totalRevenue = sales.stream()
                .map(Sale::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        summary.put("sales", sales);
        summary.put("totalRevenue", totalRevenue);
        summary.put("totalSales", sales.size());
        summary.put("from", from);
        summary.put("to", to);

        Map<String, List<Sale>> grouped = new LinkedHashMap<>();
        DateTimeFormatter formatter;

        if ("WEEK".equalsIgnoreCase(groupBy)) {
            formatter = DateTimeFormatter.ofPattern("yyyy-'W'ww");
        } else if ("MONTH".equalsIgnoreCase(groupBy)) {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM");
        } else {
            formatter = DateTimeFormatter.ofPattern("yyyy-MM-dd");
        }

        for (Sale sale : sales) {
            String key = sale.getSaleDate().format(formatter);
            grouped.computeIfAbsent(key, k -> new ArrayList<>()).add(sale);
        }

        Map<String, BigDecimal> groupedTotals = new LinkedHashMap<>();
        for (Map.Entry<String, List<Sale>> entry : grouped.entrySet()) {
            BigDecimal groupTotal = entry.getValue().stream()
                    .map(Sale::getTotalAmount)
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            groupedTotals.put(entry.getKey(), groupTotal);
        }

        summary.put("groupedSales", grouped);
        summary.put("groupedTotals", groupedTotals);

        return summary;
    }

    private String generateReceiptNumber() {
        String dateStr = LocalDate.now().format(DateTimeFormatter.ofPattern("yyyyMMdd"));
        LocalDateTime startOfDay = LocalDate.now().atStartOfDay();
        LocalDateTime endOfDay = LocalDate.now().atTime(LocalTime.MAX);
        long count = saleRepository.countTodaySales(startOfDay, endOfDay);
        return String.format("REC-%s-%04d", dateStr, count + 1);
    }
}
