package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.RefundDTO;
import com.hardwaremanagement.model.Refund;
import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.service.RefundService;
import com.hardwaremanagement.service.SaleService;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;
import jakarta.validation.Valid;

@Controller
@RequestMapping("/refunds")
public class RefundController {

    private final RefundService refundService;
    private final SaleService saleService;

    public RefundController(RefundService refundService, SaleService saleService) {
        this.refundService = refundService;
        this.saleService = saleService;
    }

    @GetMapping
    public String listRefunds(Model model) {
        model.addAttribute("refunds", refundService.findAll());
        return "refunds/list";
    }

    @GetMapping("/new/{saleId}")
    public String refundForm(@PathVariable Long saleId, Model model, RedirectAttributes redirectAttributes) {
        if (refundService.hasRefunds(saleId)) {
            redirectAttributes.addFlashAttribute("errorMessage", "A refund has already been processed for this sale.");
            return "redirect:/sales";
        }
        Sale sale = saleService.findById(saleId);
        model.addAttribute("sale", sale);
        model.addAttribute("refundDTO", new RefundDTO());
        return "refunds/form";
    }

    @PostMapping("/new/{saleId}")
    public String processRefund(@PathVariable Long saleId, @Valid @ModelAttribute RefundDTO refundDTO,
                                BindingResult result, Authentication auth, RedirectAttributes redirectAttributes, Model model) {
        if (refundService.hasRefunds(saleId)) {
            redirectAttributes.addFlashAttribute("error", "A refund has already been processed for this sale.");
            return "redirect:/sales";
        }
        if (result.hasErrors()) {
            Sale sale = saleService.findById(saleId);
            model.addAttribute("sale", sale);
            return "refunds/form";
        }
        refundService.processRefund(saleId, refundDTO, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Refund processed successfully");
        return "redirect:/refunds";
    }

    @GetMapping("/{id}")
    public String refundDetail(@PathVariable Long id, Model model) {
        Refund refund = refundService.findById(id);
        model.addAttribute("refund", refund);
        return "refunds/detail";
    }
}
