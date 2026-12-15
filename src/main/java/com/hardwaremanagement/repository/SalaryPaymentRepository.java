package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.SalaryPayment;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;

@Repository
public interface SalaryPaymentRepository extends JpaRepository<SalaryPayment, Long> {

    @Query("SELECT sp FROM SalaryPayment sp WHERE sp.employee.id = :employeeId AND sp.paymentMonth >= :fromMonth AND sp.paymentMonth <= :toMonth ORDER BY sp.paymentMonth")
    List<SalaryPayment> findByEmployeeIdAndPaymentMonthBetween(@Param("employeeId") Long employeeId,
                                                               @Param("fromMonth") YearMonth fromMonth,
                                                               @Param("toMonth") YearMonth toMonth);

    boolean existsByEmployeeIdAndPaymentMonth(Long employeeId, YearMonth paymentMonth);

    boolean existsByEmployeeIdAndPayrollDay(Long employeeId, LocalDate payrollDay);

    List<SalaryPayment> findAllByEmployeeIdAndPaymentMonthOrderByPaymentDateDesc(Long employeeId, YearMonth paymentMonth);

    // Cash-ledger queries used by payroll disbursement reporting (filter by actual payment date).
    List<SalaryPayment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDate from, LocalDate to);

    // Accrual-ledger queries used by payroll accrual reporting (filter by payroll month).
    @Query("SELECT sp FROM SalaryPayment sp WHERE sp.paymentMonth >= :fromMonth AND sp.paymentMonth <= :toMonth ORDER BY sp.paymentMonth ASC, sp.paymentDate ASC")
    List<SalaryPayment> findByPaymentMonthBetween(@Param("fromMonth") YearMonth fromMonth,
                                                  @Param("toMonth") YearMonth toMonth);
}
