package com.hardwaremanagement.service;

import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.model.SalaryPayment;
import com.hardwaremanagement.model.WorkRecord;
import com.hardwaremanagement.model.enums.SalaryType;
import com.hardwaremanagement.repository.DamageDeductionRepository;
import com.hardwaremanagement.repository.EmployeeRepository;
import com.hardwaremanagement.repository.WorkRecordRepository;
import com.hardwaremanagement.util.PDFGenerator;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.*;
import java.util.stream.Collectors;

@Service
public class PayrollService {

    private final EmployeeRepository employeeRepository;
    private final WorkRecordRepository workRecordRepository;
    private final DamageDeductionRepository damageDeductionRepository;
    private final SalaryPaymentService salaryPaymentService;
    private final PDFGenerator pdfGenerator;

    public PayrollService(EmployeeRepository employeeRepository, WorkRecordRepository workRecordRepository,
                          DamageDeductionRepository damageDeductionRepository,
                          SalaryPaymentService salaryPaymentService, PDFGenerator pdfGenerator) {
        this.employeeRepository = employeeRepository;
        this.workRecordRepository = workRecordRepository;
        this.damageDeductionRepository = damageDeductionRepository;
        this.salaryPaymentService = salaryPaymentService;
        this.pdfGenerator = pdfGenerator;
    }

    /**
     * Base component from salary type (daily rate × distinct workdays, hourly × hours, piece × tasks, monthly flat).
     */
    public BigDecimal calculateBaseSalary(Employee employee, LocalDate from, LocalDate to) {
        SalaryType type = employee.getSalaryType();
        BigDecimal baseSalary = employee.getBaseSalary();

        switch (type) {
            case MONTHLY:
                return baseSalary.setScale(2, RoundingMode.HALF_UP);

            case DAILY:
                long daysWorked = workRecordRepository.countWorkDays(employee.getId(), from, to);
                return baseSalary.multiply(BigDecimal.valueOf(daysWorked)).setScale(2, RoundingMode.HALF_UP);

            case ON_CALL:
                BigDecimal totalHours = workRecordRepository.sumHoursWorked(employee.getId(), from, to);
                return baseSalary.multiply(totalHours).setScale(2, RoundingMode.HALF_UP);

            case PIECE_RATE:
                int totalTasks = workRecordRepository.sumTasksCompleted(employee.getId(), from, to);
                return baseSalary.multiply(BigDecimal.valueOf(totalTasks)).setScale(2, RoundingMode.HALF_UP);

            default:
                return BigDecimal.ZERO;
        }
    }

    public BigDecimal calculateOvertimePay(Employee employee, LocalDate from, LocalDate to) {
        if (employee.getOvertimeHourlyRate() == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        BigDecimal otHours = workRecordRepository.sumOvertimeHours(employee.getId(), from, to);
        if (otHours == null || otHours.compareTo(BigDecimal.ZERO) <= 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return otHours.multiply(employee.getOvertimeHourlyRate()).setScale(2, RoundingMode.HALF_UP);
    }

    public BigDecimal calculateDamageDeductions(Employee employee, LocalDate from, LocalDate to) {
        BigDecimal sum = damageDeductionRepository.sumAmountByEmployeeAndDateBetween(employee.getId(), from, to);
        if (sum == null) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return sum.setScale(2, RoundingMode.HALF_UP);
    }

    /** Base + overtime − damage deductions (not below zero). */
    public BigDecimal calculateFinalSalary(Employee employee, LocalDate from, LocalDate to) {
        BigDecimal base = calculateBaseSalary(employee, from, to);
        BigDecimal ot = calculateOvertimePay(employee, from, to);
        BigDecimal damages = calculateDamageDeductions(employee, from, to);
        BigDecimal total = base.add(ot).subtract(damages);
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public Map<String, BigDecimal> getSalaryBreakdown(Employee employee, LocalDate from, LocalDate to) {
        BigDecimal base = calculateBaseSalary(employee, from, to);
        BigDecimal ot = calculateOvertimePay(employee, from, to);
        BigDecimal damages = calculateDamageDeductions(employee, from, to);
        BigDecimal finalSalary = calculateFinalSalary(employee, from, to);
        Map<String, BigDecimal> m = new HashMap<>();
        m.put("baseSalary", base);
        m.put("overtimePay", ot);
        m.put("damageDeductions", damages);
        m.put("finalSalary", finalSalary);
        return m;
    }

    /** @deprecated use {@link #calculateFinalSalary}; kept for templates that still reference {@code salary}. */
    public BigDecimal calculateSalary(Employee employee, LocalDate from, LocalDate to) {
        return calculateFinalSalary(employee, from, to);
    }

    public boolean canCalculateSalary(Employee employee, LocalDate from, LocalDate to) {
        return calculateOutstandingSalary(employee, from, to).compareTo(BigDecimal.ZERO) > 0;
    }

    /**
     * Amount still owed for the date range. Daily employees are paid at most once per calendar day
     * (base + OT − damage for that day only); monthly employees at most once per month.
     */
    public BigDecimal calculateOutstandingSalary(Employee employee, LocalDate from, LocalDate to) {
        if (employee.getSalaryType() == SalaryType.DAILY) {
            return calculateOutstandingSalaryDaily(employee, from, to);
        }
        if (employee.getSalaryType() == SalaryType.MONTHLY) {
            YearMonth month = YearMonth.from(from);
            if (salaryPaymentService.hasPaymentForMonth(employee.getId(), month)) {
                return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
            }
            return calculateFinalSalary(employee, month.atDay(1), month.atEndOfMonth())
                    .setScale(2, RoundingMode.HALF_UP);
        }
        YearMonth paymentMonth = YearMonth.from(from);
        BigDecimal calculatedSalary = calculateFinalSalary(employee, from, to);
        BigDecimal totalPaidForMonth = salaryPaymentService.getTotalPaidForMonth(employee.getId(), paymentMonth);
        BigDecimal outstanding = calculatedSalary.subtract(totalPaidForMonth);
        if (outstanding.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return outstanding.setScale(2, RoundingMode.HALF_UP);
    }

    /** Sum of (base + OT − damage) for each day in range that does not already have a salary payment. */
    private BigDecimal calculateOutstandingSalaryDaily(Employee employee, LocalDate from, LocalDate to) {
        BigDecimal total = BigDecimal.ZERO;
        for (LocalDate d = from; !d.isAfter(to); d = d.plusDays(1)) {
            if (salaryPaymentService.hasPaymentForDay(employee.getId(), d)) {
                continue;
            }
            total = total.add(calculateFinalSalary(employee, d, d));
        }
        if (total.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO.setScale(2, RoundingMode.HALF_UP);
        }
        return total.setScale(2, RoundingMode.HALF_UP);
    }

    public Map<String, Object> getPayrollSummary(LocalDate from, LocalDate to) {
        List<Employee> employees = employeeRepository.findByActiveTrue();
        Map<String, Object> summary = new HashMap<>();

        List<Map<String, Object>> employeePayroll = new ArrayList<>();
        BigDecimal totalLaborCost = BigDecimal.ZERO;
        Map<SalaryType, BigDecimal> breakdownByType = new EnumMap<>(SalaryType.class);

        for (Employee emp : employees) {
            BigDecimal grossSalary = calculateFinalSalary(emp, from, to);
            BigDecimal salary = calculateOutstandingSalary(emp, from, to);
            boolean canPay = canCalculateSalary(emp, from, to);
            boolean hasPaymentsThisMonth = salaryPaymentService.hasPaymentForMonth(emp.getId(), YearMonth.from(from));
            boolean alreadyPaid = emp.getSalaryType() == SalaryType.MONTHLY && hasPaymentsThisMonth;

            Map<String, Object> payrollEntry = new HashMap<>();
            payrollEntry.put("employee", emp);
            payrollEntry.put("salary", salary);
            payrollEntry.put("grossSalary", grossSalary);
            payrollEntry.put("canPay", canPay);
            payrollEntry.put("alreadyPaid", alreadyPaid);
            payrollEntry.put("hasPaymentsThisMonth", hasPaymentsThisMonth);
            employeePayroll.add(payrollEntry);

            if (canPay) {
                totalLaborCost = totalLaborCost.add(salary);
                breakdownByType.merge(emp.getSalaryType(), salary, BigDecimal::add);
            }
        }

        summary.put("employees", employeePayroll);
        summary.put("totalLaborCost", totalLaborCost);
        summary.put("breakdownByType", breakdownByType);
        summary.put("from", from);
        summary.put("to", to);

        return summary;
    }

    // ------------------------------------------------------------------
    // YearMonth-centric helpers: the canonical way to talk about a payroll
    // period. Every screen that is really about "one month" should use these
    // instead of passing arbitrary (from,to) date ranges that get silently
    // truncated to YearMonth.from(from).
    // ------------------------------------------------------------------

    public BigDecimal earnedAmount(Employee employee, YearMonth month) {
        return calculateFinalSalary(employee, month.atDay(1), month.atEndOfMonth());
    }

    public BigDecimal paidAmount(Employee employee, YearMonth month) {
        return salaryPaymentService.getTotalPaidForMonth(employee.getId(), month);
    }

    public BigDecimal outstanding(Employee employee, YearMonth month) {
        BigDecimal earned = earnedAmount(employee, month);
        BigDecimal paid = paidAmount(employee, month);
        BigDecimal out = earned.subtract(paid);
        if (out.compareTo(BigDecimal.ZERO) < 0) {
            return BigDecimal.ZERO;
        }
        return out.setScale(2, RoundingMode.HALF_UP);
    }

    public String paymentStatus(Employee employee, YearMonth month) {
        BigDecimal earned = earnedAmount(employee, month);
        BigDecimal paid = paidAmount(employee, month);
        if (paid.compareTo(BigDecimal.ZERO) <= 0) {
            return "UNPAID";
        }
        if (paid.compareTo(earned) >= 0) {
            return "PAID";
        }
        return "PARTIAL";
    }

    // ------------------------------------------------------------------
    // Payroll disbursement (cash) report.
    // Answers: "How much salary cash left the business between these dates?"
    // Source of truth: SalaryPayment rows filtered by paymentDate.
    // ------------------------------------------------------------------
    public Map<String, Object> getDisbursementReport(LocalDate from, LocalDate to) {
        List<SalaryPayment> payments = salaryPaymentService.getPaymentsByPaymentDateRange(from, to);

        BigDecimal totalPaid = salaryPaymentService.sumAmounts(payments);

        Map<Long, List<SalaryPayment>> byEmployee = payments.stream()
                .collect(Collectors.groupingBy(p -> p.getEmployee().getId()));

        List<Map<String, Object>> employeeSummaries = new ArrayList<>();
        for (Map.Entry<Long, List<SalaryPayment>> e : byEmployee.entrySet()) {
            List<SalaryPayment> list = e.getValue();
            Employee emp = list.get(0).getEmployee();
            BigDecimal total = salaryPaymentService.sumAmounts(list);
            LocalDate last = list.stream()
                    .map(SalaryPayment::getPaymentDate)
                    .max(Comparator.naturalOrder())
                    .orElse(null);

            Map<String, Object> row = new HashMap<>();
            row.put("employee", emp);
            row.put("totalPaid", total.setScale(2, RoundingMode.HALF_UP));
            row.put("paymentCount", list.size());
            row.put("lastPaymentDate", last);
            employeeSummaries.add(row);
        }
        employeeSummaries.sort((a, b) -> ((Employee) b.get("employee")).getFullName()
                .compareToIgnoreCase(((Employee) a.get("employee")).getFullName()));

        Map<SalaryType, BigDecimal> breakdownByType = new EnumMap<>(SalaryType.class);
        for (SalaryPayment p : payments) {
            breakdownByType.merge(p.getEmployee().getSalaryType(), p.getAmount(), BigDecimal::add);
        }

        Map<String, Object> report = new HashMap<>();
        report.put("reportType", "PAID");
        report.put("from", from);
        report.put("to", to);
        report.put("payments", payments);
        report.put("employeeSummaries", employeeSummaries);
        report.put("breakdownByType", breakdownByType);
        report.put("totalPaid", totalPaid.setScale(2, RoundingMode.HALF_UP));
        report.put("paymentCount", payments.size());
        return report;
    }

    // ------------------------------------------------------------------
    // Payroll accrual report.
    // Answers: "For these payroll months, what was earned vs paid vs owed?"
    // Produces one row per (employee, month).
    // ------------------------------------------------------------------
    public Map<String, Object> getAccrualReport(YearMonth fromMonth, YearMonth toMonth) {
        List<Employee> employees = employeeRepository.findByActiveTrue();

        List<YearMonth> months = new ArrayList<>();
        for (YearMonth m = fromMonth; !m.isAfter(toMonth); m = m.plusMonths(1)) {
            months.add(m);
        }

        List<Map<String, Object>> rows = new ArrayList<>();
        BigDecimal totalEarned = BigDecimal.ZERO;
        BigDecimal totalPaid = BigDecimal.ZERO;
        BigDecimal totalOutstanding = BigDecimal.ZERO;
        Map<SalaryType, BigDecimal> earnedByType = new EnumMap<>(SalaryType.class);
        Map<SalaryType, BigDecimal> paidByType = new EnumMap<>(SalaryType.class);

        for (Employee emp : employees) {
            for (YearMonth month : months) {
                BigDecimal earned = earnedAmount(emp, month);
                BigDecimal paid = paidAmount(emp, month);
                BigDecimal out = earned.subtract(paid);
                if (out.compareTo(BigDecimal.ZERO) < 0) {
                    out = BigDecimal.ZERO;
                }

                // Skip months with nothing to report for variable-pay employees
                // (no work records means earned = 0, and no payments means paid = 0).
                if (earned.compareTo(BigDecimal.ZERO) == 0 && paid.compareTo(BigDecimal.ZERO) == 0) {
                    continue;
                }

                Map<String, Object> row = new HashMap<>();
                row.put("employee", emp);
                row.put("month", month);
                row.put("earned", earned.setScale(2, RoundingMode.HALF_UP));
                row.put("paid", paid.setScale(2, RoundingMode.HALF_UP));
                row.put("outstanding", out.setScale(2, RoundingMode.HALF_UP));
                row.put("status", paymentStatus(emp, month));
                rows.add(row);

                totalEarned = totalEarned.add(earned);
                totalPaid = totalPaid.add(paid);
                totalOutstanding = totalOutstanding.add(out);
                earnedByType.merge(emp.getSalaryType(), earned, BigDecimal::add);
                paidByType.merge(emp.getSalaryType(), paid, BigDecimal::add);
            }
        }

        Map<String, Object> report = new HashMap<>();
        report.put("reportType", "ACCRUED");
        report.put("fromMonth", fromMonth);
        report.put("toMonth", toMonth);
        report.put("rows", rows);
        report.put("totalEarned", totalEarned.setScale(2, RoundingMode.HALF_UP));
        report.put("totalPaid", totalPaid.setScale(2, RoundingMode.HALF_UP));
        report.put("totalOutstanding", totalOutstanding.setScale(2, RoundingMode.HALF_UP));
        report.put("earnedByType", earnedByType);
        report.put("paidByType", paidByType);
        return report;
    }

    public byte[] generatePayslipPdf(Long employeeId, LocalDate from, LocalDate to) {
        Employee employee = employeeRepository.findById(employeeId)
                .orElseThrow(() -> new RuntimeException("Employee not found: " + employeeId));

        List<WorkRecord> workRecords = workRecordRepository
                .findByEmployeeIdAndWorkDateBetweenOrderByWorkDateAsc(employeeId, from, to);

        Map<String, BigDecimal> breakdown = getSalaryBreakdown(employee, from, to);

        return pdfGenerator.generatePayslip(employee, workRecords, breakdown, from, to);
    }
}
