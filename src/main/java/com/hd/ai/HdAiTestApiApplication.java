package com.hd.ai;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;

@SpringBootApplication
@RestController
public class HdAiTestApiApplication {

    public static void main(String[] args) {
        SpringApplication.run(HdAiTestApiApplication.class, args);
    }

    @GetMapping("/api/health")
    public String health() {
        return "{\"status\":\"UP\",\"application\":\"HD AI Test Management Platform\"}";
    }

    @GetMapping("/")
    public String home() {
        return "HD AI Test Management Platform - Running on port 8081";
    }
}