package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.DamageDeductionDTO;
import com.hardwaremanagement.service.DamageDeductionService;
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
@RequestMapping("/payroll/damages")
public class DamageDeductionController {

    private final DamageDeductionService damageDeductionService;
    private final EmployeeService employeeService;

    public DamageDeductionController(DamageDeductionService damageDeductionService, EmployeeService employeeService) {
        this.damageDeductionService = damageDeductionService;
        this.employeeService = employeeService;
    }

    @GetMapping
    public String list(@RequestParam Long employeeId,
                       @RequestParam(required = false) LocalDate from,
                       @RequestParam(required = false) LocalDate to,
                       Model model) {
        if (from == null) {
            from = LocalDate.now().withDayOfMonth(1);
        }
        if (to == null) {
            to = LocalDate.now();
        }
        DamageDeductionDTO dto = new DamageDeductionDTO();
        dto.setEmployeeId(employeeId);
        dto.setDeductionDate(LocalDate.now());

        model.addAttribute("employee", employeeService.findById(employeeId));
        model.addAttribute("deductions", damageDeductionService.findByEmployeeAndPeriod(employeeId, from, to));
        model.addAttribute("from", from);
        model.addAttribute("to", to);
        model.addAttribute("damageDTO", dto);
        return "payroll/damages";
    }

    @PostMapping
    public String add(@Valid @ModelAttribute("damageDTO") DamageDeductionDTO damageDTO,
                      BindingResult result,
                      @RequestParam(required = false) LocalDate from,
                      @RequestParam(required = false) LocalDate to,
                      Authentication auth,
                      Model model,
                      RedirectAttributes redirectAttributes) {
        Long employeeId = damageDTO.getEmployeeId();
        if (from == null) {
            from = LocalDate.now().withDayOfMonth(1);
        }
        if (to == null) {
            to = LocalDate.now();
        }

        if (result.hasErrors()) {
            model.addAttribute("employee", employeeService.findById(employeeId));
            model.addAttribute("deductions", damageDeductionService.findByEmployeeAndPeriod(employeeId, from, to));
            model.addAttribute("from", from);
            model.addAttribute("to", to);
            return "payroll/damages";
        }

        String recordedBy = auth != null ? auth.getName() : "System";
        damageDeductionService.save(damageDTO, recordedBy);
        redirectAttributes.addFlashAttribute("successMessage", "Damage deduction recorded");
        return "redirect:/payroll/damages?employeeId=" + employeeId + "&from=" + from + "&to=" + to;
    }
}
