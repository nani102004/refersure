package com.webapp.refermart.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String index() {
        return "Welcome to ReferSure!";
    }

    @GetMapping("/home")
    public String home() {
        return "Welcome to Home Page!";
    }
}