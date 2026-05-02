package com.talentbridge.controller;

import com.talentbridge.dto.RegisterDTO;
import com.talentbridge.entity.User;
import com.talentbridge.enums.Role;
import com.talentbridge.service.UserService;
import jakarta.validation.Valid;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.validation.BindingResult;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.servlet.mvc.support.RedirectAttributes;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private final UserService userService;

    public AuthController(UserService userService) {
        this.userService = userService;
    }

    @GetMapping("/login")
    public String loginPage(@RequestParam(value = "error", required = false) String error,
                            @RequestParam(value = "logout", required = false) String logout,
                            Model model) {
        if (error != null) {
            model.addAttribute("errorMessage", "Invalid email or password. Please try again.");
        }
        if (logout != null) {
            model.addAttribute("successMessage", "You have been logged out successfully.");
        }
        return "auth/login";
    }

    @GetMapping("/register")
    public String registerPage(Model model) {
        model.addAttribute("registerDTO", new RegisterDTO());
        model.addAttribute("roles", new Role[]{Role.STUDENT, Role.EMPLOYER});
        return "auth/register";
    }

    @PostMapping("/register")
    public String registerUser(@Valid @ModelAttribute("registerDTO") RegisterDTO registerDTO,
                               BindingResult result,
                               Model model,
                               RedirectAttributes redirectAttributes) {
        if (result.hasErrors()) {
            model.addAttribute("roles", new Role[]{Role.STUDENT, Role.EMPLOYER});
            return "auth/register";
        }

        if (!registerDTO.getPassword().equals(registerDTO.getConfirmPassword())) {
            result.rejectValue("confirmPassword", "error.confirmPassword", "Passwords do not match");
            model.addAttribute("roles", new Role[]{Role.STUDENT, Role.EMPLOYER});
            return "auth/register";
        }

        try {
            User saved = userService.registerUser(registerDTO);
            redirectAttributes.addFlashAttribute("successMessage", 
                "Registration successful! For demo purposes, use this verification token: " + saved.getVerificationToken());
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            model.addAttribute("errorMessage", e.getMessage());
            model.addAttribute("roles", new Role[]{Role.STUDENT, Role.EMPLOYER});
            return "auth/register";
        }
    }

    @GetMapping("/forgot-password")
    public String forgotPasswordPage() {
        return "auth/forgot-password";
    }

    @PostMapping("/forgot-password")
    public String processForgotPassword(@RequestParam("email") String email,
                                         RedirectAttributes redirectAttributes) {
        try {
            String token = userService.generateResetToken(email);
            redirectAttributes.addFlashAttribute("successMessage",
                    "Password reset link has been generated. Use this token to reset: " + token);
            return "redirect:/auth/reset-password";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", "No account found with that email address.");
            return "redirect:/auth/forgot-password";
        }
    }

    @GetMapping("/reset-password")
    public String resetPasswordPage() {
        return "auth/reset-password";
    }

    @PostMapping("/reset-password")
    public String processResetPassword(@RequestParam("token") String token,
                                        @RequestParam("newPassword") String newPassword,
                                        @RequestParam("confirmPassword") String confirmPassword,
                                        RedirectAttributes redirectAttributes) {
        if (!newPassword.equals(confirmPassword)) {
            redirectAttributes.addFlashAttribute("errorMessage", "Passwords do not match.");
            return "redirect:/auth/reset-password";
        }

        if (newPassword.length() < 6) {
            redirectAttributes.addFlashAttribute("errorMessage", "Password must be at least 6 characters.");
            return "redirect:/auth/reset-password";
        }

        try {
            userService.resetPassword(token, newPassword);
            redirectAttributes.addFlashAttribute("successMessage", "Password reset successfully! Please login.");
            return "redirect:/auth/login";
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
            return "redirect:/auth/reset-password";
        }
    }

    @GetMapping("/verify-email")
    public String verifyEmail(@RequestParam("token") String token, RedirectAttributes redirectAttributes) {
        try {
            userService.verifyEmail(token);
            redirectAttributes.addFlashAttribute("successMessage", "Email verified successfully! You can now login.");
        } catch (RuntimeException e) {
            redirectAttributes.addFlashAttribute("errorMessage", e.getMessage());
        }
        return "redirect:/auth/login";
    }

    @GetMapping("/verify-otp")
    public String verifyOtpPage(jakarta.servlet.http.HttpSession session, Model model) {
        String email = (String) session.getAttribute("OTP_EMAIL");
        if (email == null) return "redirect:/auth/login";
        
        userService.generateAndSendOtp(email);
        model.addAttribute("email", email);
        return "auth/verify-otp";
    }

    @PostMapping("/verify-otp")
    public String processVerifyOtp(@RequestParam("otp") String otp,
                                   jakarta.servlet.http.HttpSession session,
                                   RedirectAttributes redirectAttributes) {
        String email = (String) session.getAttribute("OTP_EMAIL");
        String targetUrl = (String) session.getAttribute("OTP_TARGET_URL");
        
        if (email == null) return "redirect:/auth/login";
        
        if (userService.verifyOtp(email, otp)) {
            session.removeAttribute("OTP_EMAIL");
            session.removeAttribute("OTP_TARGET_URL");
            session.setAttribute("2FA_VERIFIED", true);
            return "redirect:" + (targetUrl != null ? targetUrl : "/");
        } else {
            redirectAttributes.addFlashAttribute("errorMessage", "Invalid or expired OTP. Please try again.");
            return "redirect:/auth/verify-otp";
        }
    }
}
