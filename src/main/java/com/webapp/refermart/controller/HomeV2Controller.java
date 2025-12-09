package com.webapp.refermart.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import static com.webapp.refermart.constant.SecurityConstants.PUBLIC_ENDPOINT_PREFIX;

@RestController
@RequestMapping(PUBLIC_ENDPOINT_PREFIX)
public class HomeV2Controller {

    @GetMapping("/")
    public String index() {
        return "Welcome to ReferSure V2!";
    }

    @GetMapping("/home")
    public String home() {
        return "Welcome to Home Page V2!";
    }

}
