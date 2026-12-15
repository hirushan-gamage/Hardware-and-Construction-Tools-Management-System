package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.SalaryPaymentDTO;
import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.model.SalaryPayment;
import com.hardwaremanagement.model.enums.SalaryType;
import com.hardwaremanagement.repository.EmployeeRepository;
import com.hardwaremanagement.repository.SalaryPaymentRepository;
import com.hardwaremanagement.repository.WorkRecordRepository;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.context.annotation.Lazy;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

@Service
public class SalaryPaymentService {

    private static final Logger log = LoggerFactory.getLogger(SalaryPaymentService.class);

    private final SalaryPaymentRepository salaryPaymentRepository;
    private final EmployeeRepository employeeRepository;
    private final WorkRecordRepository workRecordRepository;
    private final PayrollService payrollService;

    public SalaryPaymentService(SalaryPaymentRepository salaryPaymentRepository,
                                EmployeeRepository employeeRepository,
                                WorkRecordRepository workRecordRepository,
                                @Lazy PayrollService payrollService) {
        this.salaryPaymentRepository = salaryPaymentRepository;
        this.employeeRepository = employeeRepository;
        this.workRecordRepository = workRecordRepository;
        this.payrollService = payrollService;
    }

    public boolean hasPaymentForMonth(Long employeeId, YearMonth paymentMonth) {
        return salaryPaymentRepository.existsByEmployeeIdAndPaymentMonth(employeeId, paymentMonth);
    }

    public boolean hasPaymentForDay(Long employeeId, LocalDate payrollDay) {
        if (payrollDay == null) {
            return false;
        }
        return salaryPaymentRepository.existsByEmployeeIdAndPayrollDay(employeeId, payrollDay);
    }

    public Optional<SalaryPayment> getPaymentByEmployeeAndMonth(Long employeeId, YearMonth paymentMonth) {
        List<SalaryPayment> payments = salaryPaymentRepository
                .findAllByEmployeeIdAndPaymentMonthOrderByPaymentDateDesc(employeeId, paymentMonth);
        if (payments.isEmpty()) {
            return Optional.empty();
        }
        return Optional.of(payments.get(0));
    }

    public BigDecimal getTotalPaidForMonth(Long employeeId, YearMonth paymentMonth) {
        return salaryPaymentRepository
                .findAllByEmployeeIdAndPaymentMonthOrderByPaymentDateDesc(employeeId, paymentMonth)
                .stream()
                .map(SalaryPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }

    @Transactional
    public SalaryPayment processSalaryPayment(SalaryPaymentDTO paymentDTO, String processedBy) {
        Employee employee = employeeRepository.findById(paymentDTO.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));

        LocalDate periodStart;
        LocalDate periodEnd;
        YearMonth paymentMonth = paymentDTO.getPaymentMonth();
        LocalDate payrollDay = paymentDTO.getPayrollDay();

        switch (employee.getSalaryType()) {
            case DAILY:
                if (payrollDay == null) {
                    throw new IllegalArgumentException("Payroll day is required for daily-paid employees");
                }
                if (salaryPaymentRepository.existsByEmployeeIdAndPayrollDay(employee.getId(), payrollDay)) {
                    throw new IllegalStateException(
                            "A salary payment already exists for this employee on " + payrollDay);
                }
                long worked = workRecordRepository.countWorkDays(employee.getId(), payrollDay, payrollDay);
                if (worked == 0) {
                    throw new IllegalArgumentException(
                            "No work record exists for the selected payroll day; cannot process payment");
                }
                periodStart = payrollDay;
                periodEnd = payrollDay;
                paymentMonth = YearMonth.from(payrollDay);
                paymentDTO.setPaymentMonth(paymentMonth);
                break;
            case MONTHLY:
                if (payrollDay != null) {
                    throw new IllegalArgumentException("Payroll day must be left empty for monthly employees");
                }
                if (hasPaymentForMonth(employee.getId(), paymentMonth)) {
                    throw new IllegalStateException("Payment already exists for this employee and month");
                }
                periodStart = paymentMonth.atDay(1);
                periodEnd = paymentMonth.atEndOfMonth();
                break;
            default:
                if (payrollDay != null) {
                    throw new IllegalArgumentException("Payroll day must be left empty for this salary type");
                }
                if (hasPaymentForMonth(employee.getId(), paymentMonth)) {
                    throw new IllegalStateException("Payment already exists for this employee and payroll month");
                }
                periodStart = paymentMonth.atDay(1);
                periodEnd = paymentMonth.atEndOfMonth();
                break;
        }

        BigDecimal expectedFinal = payrollService.calculateFinalSalary(employee, periodStart, periodEnd);
        if (expectedFinal.compareTo(BigDecimal.ZERO) <= 0) {
            throw new IllegalArgumentException("Calculated final salary for the period is zero; nothing to pay");
        }
        BigDecimal paidScale = paymentDTO.getAmount().setScale(2, RoundingMode.HALF_UP);
        if (paidScale.compareTo(expectedFinal) != 0) {
            throw new IllegalArgumentException(
                    "Payment amount must exactly match the calculated final salary (Rs. " + expectedFinal + ")");
        }

        SalaryPayment payment = new SalaryPayment();
        payment.setEmployee(employee);
        payment.setPaymentMonth(paymentMonth);
        payment.setPayrollDay(employee.getSalaryType() == SalaryType.DAILY ? payrollDay : null);
        payment.setPaymentDate(paymentDTO.getPaymentDate());
        payment.setAmount(paidScale);
        payment.setPaymentMethod(paymentDTO.getPaymentMethod());
        payment.setReferenceNumber(paymentDTO.getReferenceNumber());
        payment.setNotes(paymentDTO.getNotes());
        payment.setProcessedBy(processedBy);

        log.info("Processing salary payment for employee {}: {}", employee.getFullName(), paymentDTO.getAmount());
        return salaryPaymentRepository.save(payment);
    }

    public List<SalaryPayment> getPaymentsByEmployeeAndPeriod(Long employeeId, YearMonth fromMonth, YearMonth toMonth) {
        return salaryPaymentRepository.findByEmployeeIdAndPaymentMonthBetween(employeeId, fromMonth, toMonth);
    }

    public List<SalaryPayment> getAllPayments() {
        return salaryPaymentRepository.findAll();
    }

    // Cash-ledger view: payments that actually left the business between two dates.
    public List<SalaryPayment> getPaymentsByPaymentDateRange(LocalDate from, LocalDate to) {
        return salaryPaymentRepository.findByPaymentDateBetweenOrderByPaymentDateDesc(from, to);
    }

    // Accrual-ledger view: payments attributed to a range of payroll months (regardless of when paid).
    public List<SalaryPayment> getPaymentsByPaymentMonthRange(YearMonth from, YearMonth to) {
        return salaryPaymentRepository.findByPaymentMonthBetween(from, to);
    }

    public BigDecimal sumAmounts(List<SalaryPayment> payments) {
        return payments.stream()
                .map(SalaryPayment::getAmount)
                .reduce(BigDecimal.ZERO, BigDecimal::add);
    }
}
