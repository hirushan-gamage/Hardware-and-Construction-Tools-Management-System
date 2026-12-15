package com.hardwaremanagement.controller;

import com.hardwaremanagement.dto.PasswordResetDTO;
import com.hardwaremanagement.dto.UserDTO;
import com.hardwaremanagement.model.enums.Role;
import com.hardwaremanagement.service.PasswordResetService;
import com.hardwaremanagement.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
public class AuthController {

    private final UserService userService;
    private final PasswordResetService passwordResetService;

    public AuthController(UserService userService, PasswordResetService passwordResetService) {
        this.userService = userService;
        this.passwordResetService = passwordResetService;
    }

    @GetMapping("/login")
    public String loginPage() {
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("userDTO", new UserDTO());
        return "auth/register";
    }

    @PostMapping("/register")
    public String register(@Valid UserDTO userDTO, BindingResult result,
                           RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            return "auth/register";
        }

        if (!userDTO.getPassword().equals(userDTO.getConfirmPassword())) {
            model.addAttribute("errorMessage", "Passwords do not match");
            return "auth/register";
        }

        if (userService.existsByUsername(userDTO.getUsername())) {
            model.addAttribute("errorMessage", "Username already exists");
            return "auth/register";
        }

        if (userService.existsByEmail(userDTO.getEmail())) {
            model.addAttribute("errorMessage", "Email already exists");
            return "auth/register";
        }

        userDTO.setActive(false);
        userDTO.setRole(Role.STAFF);
        userDTO.setRegistrationRequest(true);
        userService.register(userDTO);
        
        redirectAttributes.addFlashAttribute("successMessage", 
            "Your registration request has been submitted successfully. An administrator must approve your account before you can log in.");
        return "redirect:/register";
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String forgotPassword(@RequestParam String email, RedirectAttributes redirectAttributes) {
        passwordResetService.createToken(email);
        redirectAttributes.addFlashAttribute("successMessage",
                "If an account exists with that email, a password reset link has been sent.");
        return "redirect:/login?resetSent";
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage(@RequestParam String token, Model model) {
        if (!passwordResetService.validateToken(token)) {
            return "redirect:/login?invalidToken";
        }
        model.addAttribute("token", token);
        model.addAttribute("passwordResetDTO", new PasswordResetDTO());
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String resetPassword(@Valid PasswordResetDTO dto, BindingResult result,
                                RedirectAttributes redirectAttributes, Model model) {
        if (result.hasErrors()) {
            model.addAttribute("token", dto.getToken());
            return "auth/reset-password";
        }

        if (!dto.getNewPassword().equals(dto.getConfirmPassword())) {
            model.addAttribute("token", dto.getToken());
            model.addAttribute("errorMessage", "Passwords do not match");
            return "auth/reset-password";
        }

        passwordResetService.resetPassword(dto.getToken(), dto.getNewPassword());
        redirectAttributes.addFlashAttribute("successMessage", "Password reset successful. Please login.");
        return "redirect:/login?passwordReset";
    }
}
