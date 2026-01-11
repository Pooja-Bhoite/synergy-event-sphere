package com.amdocs.ses.controller;

import com.amdocs.ses.model.User;
import com.amdocs.ses.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

@Controller
public class UserController {

    @Autowired
    private UserService userService;

    // Show login page (GET request)
    @GetMapping("/user/login")
    public String showLoginPage() {
        return "login";  // Returns login.html
    }

    // Handle login submission (POST request)
    @PostMapping("/user/login")
    public String loginUser(@RequestParam String email, @RequestParam String password, Model model) {
        var user = userService.validateLogin(email, password);
        if (user.isPresent()) {
            // Log user info to debug
            String role = user.get().getRole();
            Long userId = user.get().getUserId();
            System.out.println("User found: " + user.get().getName() + " with role: " + role + " and ID: " + userId);

            // Redirect to role-based page (either /organizer-dashboard/{id} or /attendee-dashboard/{id})
            if ("organizer".equals(role)) {
                return "redirect:/organizer-dashboard/" + userId;
            } else if ("attendee".equals(role)) {
                return "redirect:/attendee-dashboard/" + userId;
            } else {
                // If the role is unexpected or undefined
                model.addAttribute("message", "Invalid role detected.");
                return "login";
            }
        } else {
            model.addAttribute("message", "Invalid credentials. Please try again.");
            return "login";  // Stay on login page if credentials are invalid
        }
    }

    // Show register page (GET request)
    @GetMapping("/user/register")
    public String showRegisterPage() {
        return "register";  // Returns register.html
    }

    // Handle registration submission (POST request)
    @PostMapping("/user/register")
    public String registerUser(@RequestParam String name, @RequestParam String email,
                               @RequestParam String password, @RequestParam String role, Model model) {
        userService.registerUser(name, email, password, role);
        model.addAttribute("message", "Registration successful. Please login.");
        return "login";  // Redirects to login page after successful registration
    }

    // Show role-based page (for attendee or organizer) after login
    @GetMapping("/{role}/{id}")
    public String showRolePage(@PathVariable String role, @PathVariable Long id, Model model) {
        try {
            User user = userService.findUserById(id);
            model.addAttribute("message", "Welcome " + user.getName() + " as " + role);
            return "rolePage";  // Returns rolePage.html
        } catch (Exception e) {
            model.addAttribute("message", "User not found!");
            return "error";  // Returns a custom error page
        }
    }

    // Test rolePage route (for debugging)
    @GetMapping("/test/rolePage")
    public String testRolePage(Model model) {
        model.addAttribute("message", "Welcome to the role page.");
        return "rolePage";  // Should render rolePage.html correctly
    }
}
