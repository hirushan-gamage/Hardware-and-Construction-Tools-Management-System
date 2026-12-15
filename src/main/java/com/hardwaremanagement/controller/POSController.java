package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.CartItem;
import com.hardwaremanagement.dto.CheckoutDTO;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.service.CartService;
import com.hardwaremanagement.service.ProductService;
import com.hardwaremanagement.service.SaleService;
import com.hardwaremanagement.util.PDFGenerator;
import jakarta.servlet.http.HttpSession;
import jakarta.validation.Valid;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.math.BigDecimal;
import java.util.Map;

@Controller
@RequestMapping("/pos")
public class POSController {

    private final ProductService productService;
    private final CartService cartService;
    private final SaleService saleService;
    private final PDFGenerator pdfGenerator;

    public POSController(ProductService productService, CartService cartService,
                         SaleService saleService, PDFGenerator pdfGenerator) {
        this.productService = productService;
        this.cartService = cartService;
        this.saleService = saleService;
        this.pdfGenerator = pdfGenerator;
    }

    @GetMapping
    public String posIndex(HttpSession session, Model model) {
        model.addAttribute("products", productService.findInStock());
        model.addAttribute("cart", cartService.getCart(session));
        BigDecimal cartTotal = cartService.getCartTotal(session);
        model.addAttribute("cartTotal", cartTotal);
        model.addAttribute("cartItemCount", cartService.getCartItemCount(session));
        CheckoutDTO checkoutDTO = new CheckoutDTO();
        if (cartTotal != null && cartTotal.compareTo(BigDecimal.ZERO) > 0) {
            checkoutDTO.setAmountPaid(cartTotal);
        }
        model.addAttribute("checkoutDTO", checkoutDTO);
        return "pos/index";
    }

    @PostMapping("/cart/add")
    public String addToCart(@RequestParam Long productId, @RequestParam(defaultValue = "1") int quantity,
                            HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.addItem(session, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Item added to cart");
        return "redirect:/pos";
    }

    @PostMapping("/cart/remove/{productId}")
    public String removeFromCart(@PathVariable Long productId, HttpSession session,
                                 RedirectAttributes redirectAttributes) {
        cartService.removeItem(session, productId);
        redirectAttributes.addFlashAttribute("successMessage", "Item removed from cart");
        return "redirect:/pos";
    }

    @PostMapping("/cart/update")
    public String updateCart(@RequestParam Long productId, @RequestParam int quantity,
                             HttpSession session, RedirectAttributes redirectAttributes) {
        cartService.updateItem(session, productId, quantity);
        redirectAttributes.addFlashAttribute("successMessage", "Cart updated");
        return "redirect:/pos";
    }

    @PostMapping("/checkout")
    public String checkout(@Valid @ModelAttribute CheckoutDTO checkoutDTO, BindingResult result, 
                           HttpSession session, Authentication auth, RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("products", productService.findInStock());
            model.addAttribute("cart", cartService.getCart(session));
            BigDecimal cartTotalErr = cartService.getCartTotal(session);
            model.addAttribute("cartTotal", cartTotalErr);
            model.addAttribute("cartItemCount", cartService.getCartItemCount(session));
            if (checkoutDTO.getAmountPaid() == null && cartTotalErr != null
                    && cartTotalErr.compareTo(BigDecimal.ZERO) > 0) {
                checkoutDTO.setAmountPaid(cartTotalErr);
            }
            return "pos/index";
        }
        
        Map<Long, CartItem> cart = cartService.getCart(session);
        if (cart.isEmpty()) {
            redirectAttributes.addFlashAttribute("errorMessage", "Cart is empty");
            return "redirect:/pos";
        }

        try {
            String receiptNumber = saleService.checkout(session, checkoutDTO, auth.getName());
            redirectAttributes.addFlashAttribute("successMessage", "Sale completed! Receipt: " + receiptNumber);
            return "redirect:/pos/receipt/" + receiptNumber;
        } catch (IllegalArgumentException ex) {
            redirectAttributes.addFlashAttribute("errorMessage", ex.getMessage());
            return "redirect:/pos";
        }
    }

    @GetMapping("/receipt/{receiptNumber}")
    public String receipt(@PathVariable String receiptNumber, Model model) {
        Sale sale = saleService.findByReceiptNumber(receiptNumber);
        model.addAttribute("sale", sale);
        return "pos/receipt";
    }

    @GetMapping("/receipt/{receiptNumber}/pdf")
    public ResponseEntity<byte[]> receiptPdf(@PathVariable String receiptNumber) {
        Sale sale = saleService.findByReceiptNumber(receiptNumber);
        byte[] pdf = pdfGenerator.generateSalesReceipt(sale);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=receipt-" + receiptNumber + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }
}
