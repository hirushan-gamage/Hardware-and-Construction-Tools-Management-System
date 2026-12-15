package com.hardwaremanagement.util;

import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@ControllerAdvice
public class GlobalExceptionHandler {
    private static final org.slf4j.Logger log = org.slf4j.LoggerFactory.getLogger(GlobalExceptionHandler.class);

    @ExceptionHandler(InsufficientStockException.class)
    public String handleInsufficientStock(InsufficientStockException ex, RedirectAttributes redirectAttributes) {
        log.error("Insufficient stock: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/pos";
    }

    @ExceptionHandler(ProductNotFoundException.class)
    public String handleProductNotFound(ProductNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.error("Product not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/products";
    }

    @ExceptionHandler(DuplicateProductIdException.class)
    public String handleDuplicateProductId(DuplicateProductIdException ex, RedirectAttributes redirectAttributes) {
        log.error("Duplicate product ID: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/products";
    }

    @ExceptionHandler(InvalidTokenException.class)
    public String handleInvalidToken(InvalidTokenException ex, RedirectAttributes redirectAttributes) {
        log.error("Invalid token: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/login?invalidToken";
    }

    @ExceptionHandler(SupplierNotFoundException.class)
    public String handleSupplierNotFound(SupplierNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.error("Supplier not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/suppliers";
    }

    @ExceptionHandler(EmployeeNotFoundException.class)
    public String handleEmployeeNotFound(EmployeeNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.error("Employee not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/employees";
    }

    @ExceptionHandler(SaleNotFoundException.class)
    public String handleSaleNotFound(SaleNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.error("Sale not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/pos";
    }

    @ExceptionHandler(DeliveryNotFoundException.class)
    public String handleDeliveryNotFound(DeliveryNotFoundException ex, RedirectAttributes redirectAttributes) {
        log.error("Delivery not found: {}", ex.getMessage());
        redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
        return "redirect:/deliveries";
    }

    @ExceptionHandler(org.springframework.web.servlet.resource.NoResourceFoundException.class)
    public org.springframework.http.ResponseEntity<Void> handleNoResourceFound(org.springframework.web.servlet.resource.NoResourceFoundException ex) {
        return org.springframework.http.ResponseEntity.notFound().build();
    }

    @ExceptionHandler(Exception.class)
    public String handleGeneral(Exception ex, Model model) {
        log.error("Unexpected error: ", ex);
        model.addAttribute("errorMessage", "An unexpected error occurred: " + ex.getMessage());
        return "error/500";
    }
}
