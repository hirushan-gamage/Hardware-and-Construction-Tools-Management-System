package com.hardwaremanagement.service;

import com.hardwaremanagement.dto.EmployeeDTO;
import com.hardwaremanagement.dto.WorkRecordDTO;
import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.model.WorkRecord;
import com.hardwaremanagement.repository.EmployeeRepository;
import com.hardwaremanagement.repository.WorkRecordRepository;
import com.hardwaremanagement.util.EmployeeNotFoundException;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class EmployeeService {

    private static final Logger log = LoggerFactory.getLogger(EmployeeService.class);

    private final EmployeeRepository employeeRepository;
    private final WorkRecordRepository workRecordRepository;

    public EmployeeService(EmployeeRepository employeeRepository, WorkRecordRepository workRecordRepository) {
        this.employeeRepository = employeeRepository;
        this.workRecordRepository = workRecordRepository;
    }

    @Transactional
    public Employee save(EmployeeDTO dto) {
        Employee employee;
        if (dto.getId() != null) {
            employee = employeeRepository.findById(dto.getId())
                    .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + dto.getId()));
        } else {
            employee = new Employee();
            employee.setActive(true);
        }

        employee.setFullName(dto.getFullName());
        employee.setEmail(dto.getEmail());
        employee.setPhone(dto.getPhone());
        employee.setNic(dto.getNic());
        employee.setSalaryType(dto.getSalaryType());
        employee.setBaseSalary(dto.getBaseSalary());
        employee.setOvertimeHourlyRate(dto.getOvertimeHourlyRate());

        log.info("Saving employee: {}", dto.getFullName());
        return employeeRepository.save(employee);
    }

    public List<Employee> findAll() {
        return employeeRepository.findAll();
    }

    public List<Employee> findAllActive() {
        return employeeRepository.findByActiveTrue();
    }

    public Employee findById(Long id) {
        return employeeRepository.findById(id)
                .orElseThrow(() -> new EmployeeNotFoundException("Employee not found: " + id));
    }

    @Transactional
    public void deactivate(Long id) {
        Employee employee = findById(id);
        employee.setActive(false);
        employeeRepository.save(employee);
        log.info("Deactivated employee: {}", employee.getFullName());
    }

    @Transactional
    public WorkRecord addWorkRecord(Long employeeId, WorkRecordDTO dto, String recordedBy) {
        Employee employee = findById(employeeId);

        WorkRecord record = WorkRecord.builder()
                .employee(employee)
                .workDate(dto.getWorkDate())
                .hoursWorked(dto.getHoursWorked())
                .overtimeHours(dto.getOvertimeHours())
                .tasksCompleted(dto.getTasksCompleted())
                .notes(dto.getNotes())
                .recordedBy(recordedBy)
                .build();

        log.info("Adding work record for employee {} on {}", employee.getFullName(), dto.getWorkDate());
        return workRecordRepository.save(record);
    }

    public List<WorkRecord> getWorkRecords(Long employeeId, LocalDate from, LocalDate to) {
        return workRecordRepository.findByEmployeeIdAndWorkDateBetweenOrderByWorkDateAsc(employeeId, from, to);
    }

    public List<WorkRecord> getAllWorkRecords(Long employeeId) {
        return workRecordRepository.findByEmployeeIdOrderByWorkDateDesc(employeeId);
    }

    public long countActive() {
        return employeeRepository.countByActiveTrue();
    }
}
