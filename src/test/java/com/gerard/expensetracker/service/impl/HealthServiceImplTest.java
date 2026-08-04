package com.gerard.expensetracker.service.impl;

import com.gerard.expensetracker.dto.response.HealthResponse;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.*;

class HealthServiceImplTest {

    private final HealthServiceImpl healthService = new HealthServiceImpl();

    @Test
    void shouldReturnHealthStatus() {
        HealthResponse response = healthService.getHealth();

        assertNotNull(response);
        assertEquals("UP", response.getStatus());
        assertEquals("expense-tracker-api", response.getApplication());
        assertEquals("1.0.0", response.getVersion());
        assertNotNull(response.getTimestamp());
    }
}
