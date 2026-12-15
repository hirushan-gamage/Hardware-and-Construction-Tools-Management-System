package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.EmployeeDTO;
import com.hardwaremanagement.dto.WorkRecordDTO;
import com.hardwaremanagement.model.Employee;
import com.hardwaremanagement.service.EmployeeService;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

import java.time.LocalDate;

@Controller
@RequestMapping("/employees")
public class EmployeeController {

    private final EmployeeService employeeService;

    public EmployeeController(EmployeeService employeeService) {
        this.employeeService = employeeService;
    }

    @GetMapping
    public String listEmployees(Model model) {
        model.addAttribute("employees", employeeService.findAll());
        return "employees/list";
    }

    @GetMapping("/add")
    public String addForm(Model model) {
        model.addAttribute("employeeDTO", new EmployeeDTO());
        return "employees/form";
    }

    @PostMapping("/add")
    public String addEmployee(@Valid @ModelAttribute EmployeeDTO employeeDTO, BindingResult result,
                              RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "employees/form";
        }
        employeeService.save(employeeDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Employee added successfully");
        return "redirect:/employees";
    }

    @GetMapping("/edit/{id}")
    public String editForm(@PathVariable Long id, Model model) {
        Employee employee = employeeService.findById(id);
        EmployeeDTO dto = EmployeeDTO.builder()
                .id(employee.getId())
                .fullName(employee.getFullName())
                .email(employee.getEmail())
                .phone(employee.getPhone())
                .nic(employee.getNic())
                .salaryType(employee.getSalaryType())
                .baseSalary(employee.getBaseSalary())
                .overtimeHourlyRate(employee.getOvertimeHourlyRate())
                .active(employee.isActive())
                .build();
        model.addAttribute("employeeDTO", dto);
        return "employees/form";
    }

    @PostMapping("/edit/{id}")
    public String editEmployee(@PathVariable Long id, @Valid @ModelAttribute EmployeeDTO employeeDTO,
                               BindingResult result, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "employees/form";
        }
        employeeDTO.setId(id);
        employeeService.save(employeeDTO);
        redirectAttributes.addFlashAttribute("successMessage", "Employee updated successfully");
        return "redirect:/employees";
    }

    @PostMapping("/delete/{id}")
    public String deleteEmployee(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        employeeService.deactivate(id);
        redirectAttributes.addFlashAttribute("successMessage", "Employee deactivated successfully");
        return "redirect:/employees";
    }

    @GetMapping("/{id}/work-records")
    public String workRecords(@PathVariable Long id,
                              @RequestParam(required = false) LocalDate from,
                              @RequestParam(required = false) LocalDate to,
                              Model model) {
        Employee employee = employeeService.findById(id);

        if (from == null) from = LocalDate.now().withDayOfMonth(1);
        if (to == null) to = LocalDate.now();

        model.addAttribute("employee", employee);
        model.addAttribute("workRecords", employeeService.getWorkRecords(id, from, to));
        model.addAttribute("workRecordDTO", new WorkRecordDTO());
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        return "employees/work-records";
    }

    @PostMapping("/{id}/work-records")
    public String addWorkRecord(@PathVariable Long id, @Valid @ModelAttribute WorkRecordDTO workRecordDTO,
                                BindingResult result, Authentication auth,
                                RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            Employee employee = employeeService.findById(id);
            model.addAttribute("employee", employee);
            model.addAttribute("workRecords", employeeService.getAllWorkRecords(id));
            return "employees/work-records";
        }

        workRecordDTO.setEmployeeId(id);
        employeeService.addWorkRecord(id, workRecordDTO, auth.getName());
        redirectAttributes.addFlashAttribute("successMessage", "Work record added successfully");
        return "redirect:/employees/" + id + "/work-records";
    }
}
