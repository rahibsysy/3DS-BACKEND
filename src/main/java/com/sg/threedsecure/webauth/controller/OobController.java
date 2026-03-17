package com.sg.threedsecure.webauth.controller;

import com.sg.threedsecure.webauth.service.OobService;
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
@RequestMapping("/oob")
public class OobController {

    private static final Logger log = LoggerFactory.getLogger(OobController.class);

    @Autowired
    private OobService oobService;

    /**
     * Display OOB authentication page
     */
    @GetMapping("/authenticate")
    public String showOobAuth(@RequestParam(name = "id") String paresId,
                             @RequestParam(name = "cn") String canal,
                             HttpSession session,
                             Model model) {

        log.info("Showing OOB authentication page: paresId={}, canal={}", paresId, canal);

        try {
            String cardNumber = (String) session.getAttribute("cardNumber");
            String bank = (String) session.getAttribute("bank");

            // Process OOB push
            String result = oobService.processOobAuthentication(paresId, cardNumber, bank, canal);

            if (result != null) {
                model.addAttribute("paresId", paresId);
                model.addAttribute("canal", canal);
                return "auth/oob";
            } else {
                return "redirect:/error/failure";
            }

        } catch (Exception e) {
            log.error("Error showing OOB authentication page", e);
            return "redirect:/error/failure";
        }
    }

    /**
     * Check OOB status
     */
    @PostMapping("/verify")
    @ResponseBody
    public Map<String, Object> verifyOob(@RequestParam(name = "paresId") String paresId) {

        Map<String, Object> response = new HashMap<>();

        try {
            boolean isApproved = oobService.verifyOobStatus(paresId);

            response.put("approved", isApproved);
            response.put("message", isApproved ? "OOB approved" : "OOB pending");

        } catch (Exception e) {
            log.error("Error verifying OOB status", e);
            response.put("approved", false);
            response.put("message", "Error verifying OOB");
        }

        return response;
    }
}
