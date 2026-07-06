package com.goarental;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class LoginController {

    private final PasswordEncoder passwordEncoder;

    public LoginController(PasswordEncoder passwordEncoder) {
        this.passwordEncoder = passwordEncoder;
    }

    @GetMapping({"/", "/login"})
    public String showLoginPage() {
        return "login";
    }

    @PostMapping("/register")
    public String handleRegistration(@RequestParam String username,
                                     @RequestParam String password,
                                     @RequestParam String fullName,
                                     Model model) {
        
        // Hash the password before saving
        String hashedPassword = passwordEncoder.encode(password);
        boolean success = FileHandler.registerCustomer(username, hashedPassword, fullName);
        
        if (success) {
            model.addAttribute("success", "Account created successfully! Please login.");
        } else {
            model.addAttribute("error", "Error creating account. Try again.");
        }
        return "login";
    }
}