package com.skirja.todo.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

/**
 * Controller for serving Thymeleaf pages.
 * All pages are public - client-side JavaScript handles authentication.
 */
@Controller
public class HomeController {

    /**
     * Root endpoint - redirect to dashboard.
     * Client-side JavaScript will handle auth check and redirect if needed.
     * @return Redirect to /dashboard
     */
    @GetMapping("/")
    public String home() {
        return "redirect:/dashboard";
    }

    /**
     * Login page.
     * @return View name for login page
     */
    @GetMapping("/login")
    public String login() {
        return "login";
    }

    /**
     * Registration page.
     * @return View name for register page
     */
    @GetMapping("/register")
    public String register() {
        return "register";
    }

    /**
     * Dashboard page.
     * Client-side JavaScript checks for JWT token and redirects to /login if not authenticated.
     * @return View name for dashboard page
     */
    @GetMapping("/dashboard")
    public String dashboard() {
        return "dashboard";
    }
}
