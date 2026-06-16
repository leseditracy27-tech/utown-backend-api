package com.utown.utown_backend.controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
public class HomeController {

    @GetMapping("/")
    public String home() {
        return "🚀 uTown Backend is RUNNING!";
    }

    @GetMapping("/health")
    public String health() {
        return "OK";
    }
}