package com.hardwaremanagement.service;

import com.hardwaremanagement.model.PurchaseOrder;
import com.hardwaremanagement.model.Product;
import com.hardwaremanagement.model.enums.DeliveryStatus;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

@Service
public class ReportService {

    private final SaleService saleService;
    private final ProductService productService;
    private final SupplierService supplierService;
    private final PurchaseOrderService purchaseOrderService;
    private final PayrollService payrollService;
    private final DeliveryService deliveryService;

    public ReportService(SaleService saleService, ProductService productService,
                         SupplierService supplierService, PurchaseOrderService purchaseOrderService,
                         PayrollService payrollService, DeliveryService deliveryService) {
        this.saleService = saleService;
        this.productService = productService;
        this.supplierService = supplierService;
        this.purchaseOrderService = purchaseOrderService;
        this.payrollService = payrollService;
        this.deliveryService = deliveryService;
    }

    public Map<String, Object> getSalesReport(LocalDate from, LocalDate to, String groupBy) {
        return saleService.getSalesSummary(from, to, groupBy != null ? groupBy : "DAY");
    }

    public Map<String, Object> getStockReport(String type) {
        Map<String, Object> report = new HashMap<>();
        List<Product> products;

        if ("LOW".equalsIgnoreCase(type)) {
            products = productService.findLowStock();
        } else if ("OUT".equalsIgnoreCase(type)) {
            products = productService.findOutOfStock();
        } else {
            products = productService.findAll(org.springframework.data.domain.Pageable.unpaged()).getContent();
        }

        List<Map<String, Object>> productData = products.stream().map(p -> {
            Map<String, Object> data = new HashMap<>();
            data.put("product", p);
            data.put("stockStatus", productService.getStockStatus(p));
            return data;
        }).collect(Collectors.toList());

        report.put("products", productData);
        report.put("type", type != null ? type : "ALL");
        report.put("totalProducts", products.size());

        return report;
    }

    public Map<String, Object> getSupplierReport(Long supplierId) {
        Map<String, Object> report = new HashMap<>();

        List<PurchaseOrder> orders;
        if (supplierId != null) {
            orders = purchaseOrderService.findBySupplierId(supplierId);
            report.put("supplier", supplierService.findById(supplierId));
        } else {
            orders = purchaseOrderService.findAll();
        }

        BigDecimal totalPurchased = orders.stream()
                .map(PurchaseOrder::getTotalAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        report.put("purchaseOrders", orders);
        report.put("totalPurchased", totalPurchased);

        report.put("suppliers", supplierService.findAll());
        return report;
    }

    // Payroll report router.
    //   reportType = "PAID"    -> cash disbursements (filtered by paymentDate)
    //   reportType = "ACCRUED" -> earned vs paid vs outstanding per payroll month
    // PAID is the default because finance typically asks "what did we pay out?".
    public Map<String, Object> getPayrollReport(LocalDate from, LocalDate to, String reportType) {
        String type = (reportType == null ? "PAID" : reportType.toUpperCase());
        if ("ACCRUED".equals(type)) {
            YearMonth fromMonth = YearMonth.from(from);
            YearMonth toMonth = YearMonth.from(to);
            return payrollService.getAccrualReport(fromMonth, toMonth);
        }
        return payrollService.getDisbursementReport(from, to);
    }

    public Map<String, Object> getDeliveryReport(LocalDate from, LocalDate to, DeliveryStatus status) {
        Map<String, Object> report = deliveryService.getDeliveryReport(from, to);
        if (status != null) {
            report.put("statusFilter", status);
        }
        return report;
    }
}
