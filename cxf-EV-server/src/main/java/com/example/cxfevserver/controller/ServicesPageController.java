package com.example.cxfevserver.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class ServicesPageController {
    @GetMapping("/soap/services")
    public String servicesPage(){
        //return "forward:/services.html";
        return "forward:/template.html";
    }
}
