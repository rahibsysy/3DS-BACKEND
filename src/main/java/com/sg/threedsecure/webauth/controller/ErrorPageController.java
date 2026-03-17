package com.sg.threedsecure.webauth.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;

@Controller
@RequestMapping("/error")
public class ErrorPageController {

    @GetMapping("/success")
    public String success() {
        return "error/success";
    }

    @GetMapping("/failure")
    public String failure() {
        return "error/failure";
    }
}
