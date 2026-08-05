package com.gerard.expensetracker.controller;

import com.gerard.expensetracker.dto.response.HealthResponse;
import com.gerard.expensetracker.service.HealthService;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@Tag(name = "Health", description = "Health check endpoints")
@RestController
@RequestMapping("/api/v1")
public class HealthController {

    private final HealthService healthService;

    public HealthController(HealthService healthService) {
        this.healthService = healthService;
    }

    @Operation(summary = "Returns the application health status")
    @GetMapping("/health")
    public HealthResponse getHealth() {
        return healthService.getHealth();
    }
}
