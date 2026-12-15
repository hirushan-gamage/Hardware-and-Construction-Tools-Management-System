package com.hardwaremanagement.repository;

import com.hardwaremanagement.model.WorkRecord;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Repository
public interface WorkRecordRepository extends JpaRepository<WorkRecord, Long> {
    List<WorkRecord> findByEmployeeIdOrderByWorkDateDesc(Long employeeId);

    List<WorkRecord> findByEmployeeIdAndWorkDateBetweenOrderByWorkDateAsc(Long employeeId, LocalDate from, LocalDate to);

    @Query("SELECT COUNT(DISTINCT w.workDate) FROM WorkRecord w WHERE w.employee.id = :employeeId AND w.workDate BETWEEN :from AND :to")
    long countWorkDays(@Param("employeeId") Long employeeId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(w.overtimeHours), 0) FROM WorkRecord w WHERE w.employee.id = :employeeId AND w.workDate BETWEEN :from AND :to")
    BigDecimal sumOvertimeHours(@Param("employeeId") Long employeeId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(w.hoursWorked), 0) FROM WorkRecord w WHERE w.employee.id = :employeeId AND w.workDate BETWEEN :from AND :to")
    BigDecimal sumHoursWorked(@Param("employeeId") Long employeeId, @Param("from") LocalDate from, @Param("to") LocalDate to);

    @Query("SELECT COALESCE(SUM(w.tasksCompleted), 0) FROM WorkRecord w WHERE w.employee.id = :employeeId AND w.workDate BETWEEN :from AND :to")
    int sumTasksCompleted(@Param("employeeId") Long employeeId, @Param("from") LocalDate from, @Param("to") LocalDate to);
}
