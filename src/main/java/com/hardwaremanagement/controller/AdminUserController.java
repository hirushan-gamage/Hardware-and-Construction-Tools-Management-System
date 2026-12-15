package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.UserDTO;
import com.hardwaremanagement.model.User;
import com.hardwaremanagement.repository.LoginAuditLogRepository;
import com.hardwaremanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.data.domain.PageRequest;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/admin/users")
public class AdminUserController {

    private final UserService userService;
    private final LoginAuditLogRepository loginAuditLogRepository;

    public AdminUserController(UserService userService, LoginAuditLogRepository loginAuditLogRepository) {
        this.userService = userService;
        this.loginAuditLogRepository = loginAuditLogRepository;
    }

    @GetMapping
    public String listUsers(Model model) {
        model.addAttribute("users", userService.findAll());
        return "admin/users/list";
    }

    @GetMapping("/add")
    public String addUserForm(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        return "admin/users/form";
    }

    @PostMapping("/add")
    public String addUser(@Valid @ModelAttribute UserDTO userDTO, BindingResult result,
            Model model, RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            return "admin/users/form";
        }

        if (userService.existsByUsername(userDTO.getUsername())) {
            model.addAttribute("errorMessage", "Username already exists");
            return "admin/users/form";
        }

        if (userService.existsByEmail(userDTO.getEmail())) {
            model.addAttribute("errorMessage", "Email already exists");
            return "admin/users/form";
        }

        userService.register(userDTO);
        redirectAttributes.addFlashAttribute("successMessage", "User created successfully");
        return "redirect:/admin/users";
    }

    @GetMapping("/edit/{id}")
    public String editUserForm(@PathVariable Long id, Model model) {
        User user = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        UserDTO dto = UserDTO.builder()
                .id(user.getId())
                .username(user.getUsername())
                .email(user.getEmail())
                .role(user.getRole())
                .active(user.isActive())
                .registrationRequest(user.isRegistrationRequest())
                .build();

        model.addAttribute("userDTO", dto);
        return "admin/users/form";
    }

    @PostMapping("/edit/{id}")
    public String editUser(@PathVariable Long id, @ModelAttribute UserDTO userDTO,
            RedirectAttributes redirectAttributes) {
        User existingUser = userService.findById(id)
                .orElseThrow(() -> new RuntimeException("User not found: " + id));

        existingUser.setRole(userDTO.getRole());
        existingUser.setActive(userDTO.isActive());

        userService.save(existingUser);

        redirectAttributes.addFlashAttribute("successMessage", "User updated successfully (Role/Status updated only)");
        return "redirect:/admin/users";
    }

    @PostMapping("/deactivate/{id}")
    public String deactivateUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deactivate(id);
        redirectAttributes.addFlashAttribute("successMessage", "User deactivated successfully");
        return "redirect:/admin/users";
    }

    @PostMapping("/approve/{id}")
    public String approveUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.activate(id);
        redirectAttributes.addFlashAttribute("successMessage", "User approved and activated successfully");
        return "redirect:/admin/users";
    }

    @PostMapping("/reject/{id}")
    public String rejectUser(@PathVariable Long id, RedirectAttributes redirectAttributes) {
        userService.deleteUser(id);
        redirectAttributes.addFlashAttribute("successMessage", "User registration request rejected and removed.");
        return "redirect:/admin/users";
    }

    @GetMapping("/login-logs")
    public String loginLogs(@RequestParam(defaultValue = "0") int page,
            @RequestParam(required = false) String username,
            Model model) {
        if (username != null && !username.isBlank()) {
            model.addAttribute("logs", loginAuditLogRepository
                    .findByUsernameContainingIgnoreCaseOrderByLoginTimeDesc(username, PageRequest.of(page, 20)));
            model.addAttribute("username", username);
        } else {
            model.addAttribute("logs", loginAuditLogRepository
                    .findAllByOrderByLoginTimeDesc(PageRequest.of(page, 20)));
        }
        return "admin/users/login-logs";
    }
}
