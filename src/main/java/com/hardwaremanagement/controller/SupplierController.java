package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.SupplierDTO;
import com.hardwaremanagement.model.Supplier;
import com.hardwaremanagement.service.EmailService;
import com.hardwaremanagement.service.PurchaseOrderService;
import com.hardwaremanagement.service.SupplierService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/suppliers")
public class SupplierController {

    private final SupplierService supplierService;
    private final PurchaseOrderService purchaseOrderService;
    private final com.hardwaremanagement.service.ProductService productService;
    private final EmailService emailService;

    public SupplierController(SupplierService supplierService, PurchaseOrderService purchaseOrderService,
                              com.hardwaremanagement.service.ProductService productService,
                              EmailService emailService) {
        this.supplierService = supplierService;
        this.purchaseOrderService = purchaseOrderService;
        this.productService = productService;
        this.emailService = emailService;
    }

    @GetMapping
    public String listSuppliers(Model model) {
        model.addAttribute("suppliers", supplierService.findAll());
        return "suppliers/list";
    }

    @GetMapping("/reorder")
    public String lowStockReorder(Model model) {
        model.addAttribute("supplierLowStock", supplierService.getLowStockLinesBySupplier());
        return "suppliers/reorder";
    }

    @PostMapping("/reorder/{supplierId}/email")
    public String emailReorderRequest(@PathVariable Long supplierId, RedirectAttributes redirectAttributes) {
        com.hardwaremanagement.model.Supplier supplier = supplierService.findById(supplierId);
        java.util.List<com.hardwaremanagement.model.Product> lines = supplierService.getLowStockProductsForSupplier(supplierId);
        if (lines.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "No low-stock items linked to this supplier.");
            return "redirect:/suppliers/reorder";
        }
        if (supplier.getEmail() == null || supplier.getEmail().isBlank()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Supplier has no email address on file.");
            return "redirect:/suppliers/reorder";
        }
        emailService.sendSupplierReorderEmail(supplier, lines);
        redirectAttributes.addFlashAttribute("successMessage", "Reorder request emailed to " + supplier.getEmail());
        return "redirect:/suppliers/reorder";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("supplierDTO", new SupplierDTO());
        model.addAttribute("allProducts", productService.findAllList());
        return "suppliers/form";
    }

    @PostMapping("/add")
    public String addSupplier(@Valid @ModelAttribute SupplierDTO supplierDTO, BindingResult result,
                              Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allProducts", productService.findAllList());
            return "suppliers/form";
        }
        supplierService.save(supplierDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier added successfully");
        return "redirect:/suppliers";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Supplier supplier = supplierService.findById(id);
        java.util.List<Long> productIds = supplier.getProducts().stream()
                .map(com.hardwaremanagement.model.Product::getId)
                .collect(java.util.stream.Collectors.toList());

        SupplierDTO dto = SupplierDTO.builder()
                .id(supplier.getId())
                .name(supplier.getName())
                .contactPerson(supplier.getContactPerson())
                .phone(supplier.getPhone())
                .email(supplier.getEmail())
                .address(supplier.getAddress())
                .notes(supplier.getNotes())
                .productIds(productIds)
                .build();
        model.addAttribute("supplierDTO", dto);
        model.addAttribute("allProducts", productService.findAllList());
        return "suppliers/form";
    }

    @PostMapping("/edit/{id}")
    public String editSupplier(@PathVariable Long id, @Valid @ModelAttribute SupplierDTO supplierDTO,
                               BindingResult result, Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("allProducts", productService.findAllList());
            return "suppliers/form";
        }
        supplierDTO.setId(id);
        supplierService.save(supplierDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier updated successfully");
        return "redirect:/suppliers";
    }

    @PostMapping("/delete/{id}")
    public String deleteSupplier(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        supplierService.deactivate(id);
        redirectAttributes.addFlashAttribute("successMessage", "Supplier deactivated successfully");
        return "redirect:/suppliers";
    }

    @GetMapping("/{id}")
    public String supplierDetail(@PathVariable Long id, Model model) {
        Supplier supplier = supplierService.findById(id);
        model.addAttribute("supplier", supplier);
        model.addAttribute("purchaseOrders", purchaseOrderService.findBySupplierId(id));
        return "suppliers/detail";
    }


}
