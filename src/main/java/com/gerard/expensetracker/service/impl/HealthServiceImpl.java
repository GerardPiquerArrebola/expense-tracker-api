package com.gerard.expensetracker.service.impl;

import com.gerard.expensetracker.dto.response.HealthResponse;
import com.gerard.expensetracker.service.HealthService;
import org.springframework.stereotype.Service;

import java.time.Instant;

@Service
public class HealthServiceImpl implements HealthService {

    @Override
    public HealthResponse getHealth() {
        return new HealthResponse("UP", "expense-tracker-api", "1.0.0", Instant.now());
    }
}
