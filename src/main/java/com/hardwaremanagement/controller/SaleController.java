package com.hardwaremanagement.controller;

import com.hardwaremanagement.model.Sale;
import com.hardwaremanagement.service.SaleService;
import com.hardwaremanagement.service.RefundService;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/sales")
public class SaleController {

    private final SaleService saleService;
    private final RefundService refundService;

    public SaleController(SaleService saleService, RefundService refundService) {
        this.saleService = saleService;
        this.refundService = refundService;
    }

    @GetMapping
    public String listSales(@RequestParam(defaultValue = "0") int page, Model model) {
        Page<Sale> sales = saleService.findAll(PageRequest.of(page, 15));
        model.addAttribute("sales", sales.getContent());
        model.addAttribute("page", sales);
        
        // Check which sales have refunds
        Map<Long, Boolean> hasRefunds = new HashMap<>();
        for (Sale sale : sales.getContent()) {
            hasRefunds.put(sale.getId(), refundService.hasRefunds(sale.getId()));
        }
        model.addAttribute("hasRefunds", hasRefunds);
        
        return "sales/list";
    }

    @GetMapping("/{id}")
    public String viewSale(@PathVariable Long id, Model model) {
        Sale sale = saleService.findById(id);
        model.addAttribute("sale", sale);
        return "sales/detail";
    }

    @GetMapping("/receipt/{receiptNumber}")
    public String viewByReceipt(@PathVariable String receiptNumber, Model model) {
        Sale sale = saleService.findByReceiptNumber(receiptNumber);
        model.addAttribute("sale", sale);
        return "sales/detail";
    }
}
