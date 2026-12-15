package com.hardwaremanagement.controller;

import com.hardwaremanagement.model.enums.DeliveryStatus;
import com.hardwaremanagement.service.ReportService;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;

import java.time.LocalDate;
import java.util.Map;

@Controller
@RequestMapping("/reports")
public class ReportController {

    private final ReportService reportService;

    public ReportController(ReportService reportService) {
        this.reportService = reportService;
    }

    @GetMapping("/sales")
    public String salesReport(@RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false, defaultValue = "DAY") String groupBy,
            Model model) {
        if (from == null)
            from = LocalDate.now().withDayOfMonth(1);
        if (to == null)
            to = LocalDate.now();

        Map<String, Object> report = reportService.getSalesReport(from, to, groupBy);
        model.addAllAttributes(report);
        model.addAttribute("groupBy", groupBy);
        return "reports/sales";
    }

    @GetMapping("/stock")
    public String stockReport(@RequestParam(required = false, defaultValue = "ALL") String type, Model model) {
        Map<String, Object> report = reportService.getStockReport(type);
        model.addAllAttributes(report);
        return "reports/stock";
    }

    @GetMapping("/supplier")
    public String supplierReport(@RequestParam(required = false) Long supplierId, Model model) {
        Map<String, Object> report = reportService.getSupplierReport(supplierId);
        model.addAllAttributes(report);
        model.addAttribute("selectedSupplierId", supplierId);
        return "reports/supplier";
    }

    @GetMapping("/payroll")
    public String payrollReport(@RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false, defaultValue = "PAID") String reportType,
            Model model) {
        if (from == null)
            from = LocalDate.now().withDayOfMonth(1);
        if (to == null)
            to = LocalDate.now();

        Map<String, Object> report = reportService.getPayrollReport(from, to, reportType);
        model.addAllAttributes(report);
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("reportType", reportType == null ? "PAID" : reportType.toUpperCase());
        return "reports/payroll";
    }

    @GetMapping("/delivery")
    public String deliveryReport(@RequestParam(required = false) LocalDate from,
            @RequestParam(required = false) LocalDate to,
            @RequestParam(required = false) DeliveryStatus status,
            Model model) {
        if (from == null)
            from = LocalDate.now().withDayOfMonth(1);
        if (to == null)
            to = LocalDate.now();

        Map<String, Object> report = reportService.getDeliveryReport(from, to, status);
        model.addAllAttributes(report);
        model.addAttribute("selectedStatus", status);
        return "reports/delivery";
    }
}
