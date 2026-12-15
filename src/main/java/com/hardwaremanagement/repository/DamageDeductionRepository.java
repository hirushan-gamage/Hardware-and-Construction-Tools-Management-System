package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.DamageDeduction;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface DamageDeductionRepository extends JpaRepository<DamageDeduction, Long> {

    List<DamageDeduction> findByEmployeeIdAndDeductionDateBetweenOrderByDeductionDateDesc(
            Long employeeId, LocalDate from, LocalDate to);

    @Query("SELECT COALESCE(SUM(d.amount), 0) FROM DamageDeduction d WHERE d.employee.id = :employeeId "
            + "AND d.deductionDate BETWEEN :from AND :to")
    BigDecimal sumAmountByEmployeeAndDateBetween(@Param("employeeId") Long employeeId,
                                                 @Param("from") LocalDate from,
                                                 @Param("to") LocalDate to);
}
