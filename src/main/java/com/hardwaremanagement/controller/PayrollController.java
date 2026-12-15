package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.SalaryPaymentDTO;
import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.model.SalaryPayment;
import com.hardwaremanagement.model.enums.SalaryType;
import com.hardwaremanagement.service.EmployeeService;
import com.hardwaremanagement.service.PayrollService;
import com.hardwaremanagement.service.SalaryPaymentService;
import org.springframework.http.HttpHeaders;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import jakarta.validation.Valid;
import java.math.BigDecimal;
import java.security.Principal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Map;

@Controller
@RequestMapping("/payroll")
public class PayrollController {

    private final PayrollService payrollService;
    private final EmployeeService employeeService;
    private final SalaryPaymentService salaryPaymentService;

    public PayrollController(PayrollService payrollService, EmployeeService employeeService,
                           SalaryPaymentService salaryPaymentService) {
        this.payrollService = payrollService;
        this.employeeService = employeeService;
        this.salaryPaymentService = salaryPaymentService;
    }

    @GetMapping
    public String payrollList(@RequestParam(required = false) LocalDate from,
                              @RequestParam(required = false) LocalDate to,
                              Model model) {
        if (from == null) from = LocalDate.now().withDayOfMonth(1);
        if (to == null) to = LocalDate.now();

        Map<String, Object> summary = payrollService.getPayrollSummary(from, to);
        model.addAttribute("employees", summary.get("employees"));
        model.addAttribute("totalLaborCost", summary.get("totalLaborCost"));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "payroll/list";
    }

    @GetMapping("/{employeeId}")
    public String payrollDetail(@PathVariable Long employeeId,
                                @RequestParam(required = false) LocalDate from,
                                @RequestParam(required = false) LocalDate to,
                                Model model) {
        if (from == null) from = LocalDate.now().withDayOfMonth(1);
        if (to == null) to = LocalDate.now();

        Employee employee = employeeService.findById(employeeId);
        boolean canCalculateSalary = payrollService.canCalculateSalary(employee, from, to);
        boolean hasPaymentsThisMonth = salaryPaymentService.hasPaymentForMonth(employeeId, YearMonth.from(from));
        BigDecimal totalPaidThisMonth = salaryPaymentService.getTotalPaidForMonth(employeeId, YearMonth.from(from));
        BigDecimal outstandingSalary = payrollService.calculateOutstandingSalary(employee, from, to);
        model.addAttribute("employee", employee);
        model.addAttribute("salary", payrollService.calculateFinalSalary(employee, from, to));
        model.addAttribute("salaryBreakdown", payrollService.getSalaryBreakdown(employee, from, to));
        model.addAttribute("canCalculateSalary", canCalculateSalary);
        model.addAttribute("hasPaymentsThisMonth", hasPaymentsThisMonth);
        model.addAttribute("totalPaidThisMonth", totalPaidThisMonth);
        model.addAttribute("outstandingSalary", outstandingSalary);
        model.addAttribute("workRecords", employeeService.getWorkRecords(employeeId, from, to));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "payroll/detail";
    }

    @GetMapping("/{employeeId}/pdf")
    public ResponseEntity<byte[]> downloadPayslip(@PathVariable Long employeeId,
                                                    @RequestParam(required = false) LocalDate from,
                                                    @RequestParam(required = false) LocalDate to) {
        if (from == null) from = LocalDate.now().withDayOfMonth(1);
        if (to == null) to = LocalDate.now();

        byte[] pdf = payrollService.generatePayslipPdf(employeeId, from, to);
        Employee employee = employeeService.findById(employeeId);

        return ResponseEntity.ok()
                .header(HttpHeaders.CONTENT_DISPOSITION, "attachment; filename=payslip-" +
                        employee.getFullName().replace(" ", "_") + ".pdf")
                .contentType(MediaType.APPLICATION_PDF)
                .body(pdf);
    }

    @GetMapping("/{employeeId}/pay")
    public String showPaymentForm(@PathVariable Long employeeId,
                                  @RequestParam(required = false) YearMonth paymentMonth,
                                  @RequestParam(required = false) LocalDate payrollDay,
                                  Model model) {
        Employee employee = employeeService.findById(employeeId);

        LocalDate periodStart;
        LocalDate periodEnd;
        boolean alreadyPaid;
        YearMonth displayMonth;

        if (employee.getSalaryType() == SalaryType.DAILY) {
            if (payrollDay == null) {
                payrollDay = LocalDate.now();
            }
            displayMonth = YearMonth.from(payrollDay);
            if (paymentMonth == null) {
                paymentMonth = displayMonth;
            }
            periodStart = payrollDay;
            periodEnd = payrollDay;
            alreadyPaid = salaryPaymentService.hasPaymentForDay(employeeId, payrollDay);
        } else {
            if (paymentMonth == null) {
                paymentMonth = YearMonth.now();
            }
            displayMonth = paymentMonth;
            periodStart = paymentMonth.atDay(1);
            periodEnd = paymentMonth.atEndOfMonth();
            alreadyPaid = salaryPaymentService.hasPaymentForMonth(employeeId, paymentMonth);
        }

        BigDecimal totalPaidThisMonth = salaryPaymentService.getTotalPaidForMonth(employeeId, displayMonth);
        BigDecimal calculatedSalary = payrollService.calculateFinalSalary(employee, periodStart, periodEnd);
        BigDecimal outstandingSalary = calculatedSalary.subtract(totalPaidThisMonth);
        if (outstandingSalary.compareTo(BigDecimal.ZERO) < 0) {
            outstandingSalary = BigDecimal.ZERO;
        }

        if (employee.getSalaryType() == SalaryType.DAILY) {
            outstandingSalary = calculatedSalary;
            if (alreadyPaid) {
                outstandingSalary = BigDecimal.ZERO;
            }
        }

        if (!alreadyPaid && calculatedSalary.compareTo(BigDecimal.ZERO) > 0) {
            SalaryPaymentDTO paymentDTO = new SalaryPaymentDTO();
            paymentDTO.setEmployeeId(employeeId);
            paymentDTO.setPaymentMonth(displayMonth);
            paymentDTO.setPayrollDay(employee.getSalaryType() == SalaryType.DAILY ? payrollDay : null);
            paymentDTO.setPaymentDate(LocalDate.now());
            paymentDTO.setAmount(calculatedSalary);
            paymentDTO.setPaymentMethod("Bank Transfer");

            model.addAttribute("paymentDTO", paymentDTO);
        }

        model.addAttribute("employee", employee);
        model.addAttribute("paymentMonth", displayMonth);
        model.addAttribute("payrollDay", employee.getSalaryType() == SalaryType.DAILY ? payrollDay : null);
        model.addAttribute("alreadyPaid", alreadyPaid);
        model.addAttribute("calculatedSalary", calculatedSalary);
        model.addAttribute("salaryBreakdown", payrollService.getSalaryBreakdown(employee, periodStart, periodEnd));
        model.addAttribute("totalPaidThisMonth", totalPaidThisMonth);
        model.addAttribute("outstandingSalary", outstandingSalary);

        if (alreadyPaid && employee.getSalaryType() != SalaryType.DAILY) {
            SalaryPayment existingPayment = salaryPaymentService.getPaymentByEmployeeAndMonth(employeeId, displayMonth)
                    .orElse(null);
            model.addAttribute("existingPayment", existingPayment);
        }

        return "payroll/payment-form";
    }

    @PostMapping("/{employeeId}/pay")
    public String processPayment(@PathVariable Long employeeId,
                                 @Valid @ModelAttribute("paymentDTO") SalaryPaymentDTO paymentDTO,
                                 BindingResult result,
                                 Principal principal,
                                 RedirectAttributes redirectAttributes,
                                 Model model) {

        Employee employee = employeeService.findById(employeeId);

        LocalDate periodStart = paymentDTO.getPaymentMonth().atDay(1);
        LocalDate periodEnd = paymentDTO.getPaymentMonth().atEndOfMonth();
        if (employee.getSalaryType() == SalaryType.DAILY && paymentDTO.getPayrollDay() != null) {
            periodStart = paymentDTO.getPayrollDay();
            periodEnd = paymentDTO.getPayrollDay();
        }

        if (result.hasErrors()) {
            BigDecimal calculatedSalary = payrollService.calculateFinalSalary(employee, periodStart, periodEnd);
            BigDecimal totalPaidThisMonth = salaryPaymentService.getTotalPaidForMonth(employeeId, paymentDTO.getPaymentMonth());
            BigDecimal outstandingSalary = calculatedSalary.subtract(totalPaidThisMonth);
            if (outstandingSalary.compareTo(BigDecimal.ZERO) < 0) {
                outstandingSalary = BigDecimal.ZERO;
            }
            model.addAttribute("employee", employee);
            model.addAttribute("paymentMonth", paymentDTO.getPaymentMonth());
            model.addAttribute("payrollDay", paymentDTO.getPayrollDay());
            model.addAttribute("alreadyPaid", false);
            model.addAttribute("calculatedSalary", calculatedSalary);
            model.addAttribute("salaryBreakdown", payrollService.getSalaryBreakdown(employee, periodStart, periodEnd));
            model.addAttribute("totalPaidThisMonth", totalPaidThisMonth);
            model.addAttribute("outstandingSalary", outstandingSalary);
            return "payroll/payment-form";
        }

        try {
            String processedBy = principal != null ? principal.getName() : "System";
            SalaryPayment payment = salaryPaymentService.processSalaryPayment(paymentDTO, processedBy);

            redirectAttributes.addFlashAttribute("successMessage",
                    "Salary payment of Rs. " + payment.getAmount() + " processed successfully for " +
                    employee.getFullName() + " for " + payment.getPaymentMonth());

            if (employee.getSalaryType() == SalaryType.DAILY && payment.getPayrollDay() != null) {
                return "redirect:/payroll/" + employeeId + "?from=" + payment.getPayrollDay() + "&to=" + payment.getPayrollDay();
            }
            return "redirect:/payroll/" + employeeId + "?from=" + paymentDTO.getPaymentMonth().atDay(1) +
                   "&to=" + paymentDTO.getPaymentMonth().atEndOfMonth();

        } catch (IllegalStateException | IllegalArgumentException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            if (employee.getSalaryType() == SalaryType.DAILY && paymentDTO.getPayrollDay() != null) {
                return "redirect:/payroll/" + employeeId + "/pay?payrollDay=" + paymentDTO.getPayrollDay();
            }
            return "redirect:/payroll/" + employeeId + "/pay?paymentMonth=" + paymentDTO.getPaymentMonth();
        }
    }

    @GetMapping("/payments")
    public String paymentHistory(@RequestParam(required = false) Long employeeId,
                                 @RequestParam(required = false) YearMonth fromMonth,
                                 @RequestParam(required = false) YearMonth toMonth,
                                 Model model) {
        if (fromMonth == null) fromMonth = YearMonth.now().minusMonths(3);
        if (toMonth == null) toMonth = YearMonth.now();

        List<SalaryPayment> payments;
        if (employeeId != null) {
            payments = salaryPaymentService.getPaymentsByEmployeeAndPeriod(employeeId, fromMonth, toMonth);
            Employee employee = employeeService.findById(employeeId);
            model.addAttribute("employee", employee);
        } else {
            payments = salaryPaymentService.getAllPayments();
        }

        // Add employees list for filter dropdown
        List<Employee> employees = employeeService.findAllActive();
        model.addAttribute("employees", employees);
        model.addAttribute("payments", payments);
        model.addAttribute("fromMonth", fromMonth);
        model.addAttribute("toMonth", toMonth);
        model.addAttribute("employeeId", employeeId);

        return "payroll/payment-history";
    }
}
