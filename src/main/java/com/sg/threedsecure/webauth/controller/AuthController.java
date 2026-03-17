package com.sg.threedsecure.webauth.controller;

import com.sg.threedsecure.webauth.model.dto.AuthRequest;
import com.sg.threedsecure.webauth.model.dto.AuthResponse;
import com.sg.threedsecure.webauth.model.dto.TransactionInitRequest;
import com.sg.threedsecure.webauth.service.AuthService;
import jakarta.servlet.http.HttpSession;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@Controller
@RequestMapping("/auth")
public class AuthController {

    private static final Logger log = LoggerFactory.getLogger(AuthController.class);

    @Autowired
    private AuthService authService;

    /**
     * Display login page with transaction details
     */
    @GetMapping("/login")
    public String showLogin(@RequestParam(name = "id") String paresId,
                           @RequestParam(name = "cn") String canal,
                           Model model,
                           HttpSession session) {

        log.info("Showing login page: paresId={}, canal={}", paresId, canal);

        try {
            // Fetch transaction details
            AuthResponse response = authService.authenticate(paresId, canal);

            if (response != null) {
                model.addAttribute("transaction", response);

                // Store in session for later use
                session.setAttribute("paresId", paresId);
                session.setAttribute("canal", canal);
                session.setAttribute("cardNumber", response.getMaskedCardNumber());
                session.setAttribute("bank", response.getBankName());

                // Check OOB availability
                boolean oobAvailable = authService.isOobAvailable(paresId, response.getMaskedCardNumber(), response.getBankName());
                session.setAttribute("oobAvailable", oobAvailable);

                return "auth/login";
            } else {
                log.error("Failed to fetch transaction details");
                return "redirect:/error/failure";
            }

        } catch (Exception e) {
            log.error("Error showing login page", e);
            return "redirect:/error/failure";
        }
    }

    /**
     * Process login form submission
     */
    @PostMapping("/login")
    public String processLogin(@RequestParam(name = "password") String password,
                              HttpSession session,
                              Model model) {

        String paresId = (String) session.getAttribute("paresId");
        String canal = (String) session.getAttribute("canal");

        log.info("Processing login: paresId={}", paresId);

        try {
            // Validate password
            if (authService.validatePassword(paresId, password)) {
                log.info("Password validated successfully");
                return "redirect:/error/success";
            } else {
                log.warn("Invalid password");
                model.addAttribute("error", "Invalid password. Please try again.");

                return "auth/login";
            }

        } catch (Exception e) {
            log.error("Error processing login", e);
            return "redirect:/error/failure";
        }
    }

    /**
     * Handle login validation API call
     */
    @PostMapping("/validate")
    @ResponseBody
    public Map<String, Object> validateLogin(@RequestBody AuthRequest request,
                                            HttpSession session) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean isValid = authService.validatePassword(request.getParesId(), request.getPassword());

            response.put("success", isValid);
            response.put("message", isValid ? "Authentication successful" : "Invalid credentials");

            if (isValid) {
                session.setAttribute("authenticated", true);
                response.put("redirectUrl", "/error/success");
            }

        } catch (Exception e) {
            log.error("Error validating login", e);
            response.put("success", false);
            response.put("message", "An error occurred");
        }

        return response;
    }

    /**
     * Initialize a transaction from frontend form data.
     */
    @PostMapping("/init")
    @ResponseBody
    public Map<String, Object> initTransaction(@RequestBody TransactionInitRequest request) {
        Map<String, Object> response = new HashMap<>();

        try {
            String paresId = authService.initTransaction(request);
            response.put("success", true);
            response.put("paresId", paresId);
        } catch (Exception e) {
            log.error("Error initializing transaction", e);
            response.put("success", false);
            response.put("message", "Failed to initialize transaction");
        }

        return response;
    }
}
