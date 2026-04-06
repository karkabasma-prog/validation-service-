package com.compliance.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HelloController {

    @GetMapping("/")
    public String hello() {
        return "SQL Compliance Engine is running!";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}