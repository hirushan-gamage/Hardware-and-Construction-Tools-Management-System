package com.hardwaremanagement.controller;

import com.hardwaremanagement.service.*;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class DashboardController {

    private final ProductService productService;
    private final SaleService saleService;
    private final SupplierService supplierService;
    private final DeliveryService deliveryService;
    private final PurchaseOrderService purchaseOrderService;
    private final EmployeeService employeeService;

    public DashboardController(ProductService productService, SaleService saleService,
            SupplierService supplierService, DeliveryService deliveryService,
            PurchaseOrderService purchaseOrderService, EmployeeService employeeService) {
        this.productService = productService;
        this.saleService = saleService;
        this.supplierService = supplierService;
        this.deliveryService = deliveryService;
        this.purchaseOrderService = purchaseOrderService;
        this.employeeService = employeeService;
    }

    @GetMapping("/dashboard")
    public String dashboard(Model model) {
        model.addAttribute("totalProducts", productService.countAll());
        model.addAttribute("lowStockCount", productService.countLowStock());
        model.addAttribute("outOfStockCount", productService.countOutOfStock());
        model.addAttribute("todayRevenue", saleService.getTodayTotal());
        model.addAttribute("totalSuppliersCount", supplierService.count());
        model.addAttribute("pendingDeliveriesCount", deliveryService.countPending());
        model.addAttribute("pendingOrdersCount", purchaseOrderService.countPending());
        model.addAttribute("activeEmployeesCount", employeeService.countActive());
        return "dashboard";
    }
}
