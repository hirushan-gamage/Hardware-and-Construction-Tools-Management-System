package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.DamageDeductionDTO;
import com.hardwaremanagement.model.DamageDeduction;
import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.repository.DamageDeductionRepository;
import com.hardwaremanagement.repository.EmployeeRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class DamageDeductionService {

    private final DamageDeductionRepository damageDeductionRepository;
    private final EmployeeRepository employeeRepository;

    public DamageDeductionService(DamageDeductionRepository damageDeductionRepository,
                                  EmployeeRepository employeeRepository) {
        this.damageDeductionRepository = damageDeductionRepository;
        this.employeeRepository = employeeRepository;
    }

    @Transactional
    public DamageDeduction save(DamageDeductionDTO dto, String recordedBy) {
        Employee employee = employeeRepository.findById(dto.getEmployeeId())
                .orElseThrow(() -> new IllegalArgumentException("Employee not found"));
        DamageDeduction d = new DamageDeduction();
        d.setEmployee(employee);
        d.setDeductionDate(dto.getDeductionDate());
        d.setAmount(dto.getAmount());
        d.setDescription(dto.getDescription().trim());
        d.setRecordedBy(recordedBy);
        return damageDeductionRepository.save(d);
    }

    public List<DamageDeduction> findByEmployeeAndPeriod(Long employeeId, LocalDate from, LocalDate to) {
        return damageDeductionRepository.findByEmployeeIdAndDeductionDateBetweenOrderByDeductionDateDesc(
                employeeId, from, to);
    }
}
