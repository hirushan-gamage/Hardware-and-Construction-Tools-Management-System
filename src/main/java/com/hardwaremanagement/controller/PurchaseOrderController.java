package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.PurchaseOrderDTO;
import com.hardwaremanagement.model.PurchaseOrder;
import com.hardwaremanagement.model.enums.PaymentStatus;
import com.hardwaremanagement.model.enums.PurchaseOrderStatus;
import com.hardwaremanagement.service.ProductService;
import com.hardwaremanagement.service.PurchaseOrderService;
import com.hardwaremanagement.service.SupplierService;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/purchase-orders")
public class PurchaseOrderController {

    private final PurchaseOrderService purchaseOrderService;
    private final SupplierService supplierService;
    private final ProductService productService;

    public PurchaseOrderController(PurchaseOrderService purchaseOrderService,
                                    SupplierService supplierService,
                                    ProductService productService) {
        this.purchaseOrderService = purchaseOrderService;
        this.supplierService = supplierService;
        this.productService = productService;
    }

    @GetMapping
    public String listOrders(@RequestParam(required = false) PurchaseOrderStatus status,
                             @RequestParam(required = false) Long supplierId,
                             Model model) {
        if (status != null) {
            model.addAttribute("orders", purchaseOrderService.findByStatus(status));
        } else if (supplierId != null) {
            model.addAttribute("orders", purchaseOrderService.findBySupplierId(supplierId));
        } else {
            model.addAttribute("orders", purchaseOrderService.findAll());
        }
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("selectedStatus", status);
        return "purchase-orders/list";
    }

    @GetMapping("/new")
    public String newOrderForm(Model model) {
        model.addAttribute("purchaseOrderDTO", new PurchaseOrderDTO());
        model.addAttribute("suppliers", supplierService.findAll());
        model.addAttribute("products", productService.findAll(Pageable.unpaged()).getContent());
        return "purchase-orders/form";
    }

    @PostMapping("/new")
    public String createOrder(@Valid @ModelAttribute PurchaseOrderDTO dto, BindingResult result, RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("products", productService.findAll(Pageable.unpaged()).getContent());
            return "purchase-orders/form";
        }
        try {
            purchaseOrderService.createOrder(dto);
        } catch (Exception e) {
            result.reject("global", e.getMessage());
            model.addAttribute("suppliers", supplierService.findAll());
            model.addAttribute("products", productService.findAll(Pageable.unpaged()).getContent());
            return "purchase-orders/form";
        }
        redirectAttributes.addFlashAttribute("successMessage", "Purchase order created successfully");
        return "redirect:/purchase-orders";
    }

    @GetMapping("/{id}")
    public String orderDetail(@PathVariable Long id, Model model) {
        PurchaseOrder order = purchaseOrderService.findById(id);
        model.addAttribute("order", order);
        return "purchase-orders/detail";
    }

    @PostMapping("/{id}/receive")
    public String receiveOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        purchaseOrderService.receiveOrder(id);
        redirectAttributes.addFlashAttribute("successMessage", "Order marked as received. Stock updated.");
        return "redirect:/purchase-orders/" + id;
    }

    @PostMapping("/{id}/cancel")
    public String cancelOrder(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        purchaseOrderService.cancelOrder(id);
        redirectAttributes.addFlashAttribute("successMessage", "Order cancelled");
        return "redirect:/purchase-orders/" + id;
    }

    @PostMapping("/{id}/payment-status")
    public String updatePaymentStatus(@PathVariable Long id, 
                                       @RequestParam PaymentStatus paymentStatus,
                                       @RequestParam(required = false) String redirectUrl,
                                       RedirectAttributes redirectAttributes) {
        purchaseOrderService.updatePaymentStatus(id, paymentStatus);
        redirectAttributes.addFlashAttribute("successMessage", "Payment status updated");
        return "redirect:" + (redirectUrl != null ? redirectUrl : "/purchase-orders/" + id);
    }
}
