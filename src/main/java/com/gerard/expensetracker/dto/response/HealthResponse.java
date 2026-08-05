package com.gerard.expensetracker.dto.response;

import lombok.AllArgsConstructor;
import lombok.Getter;

import java.time.Instant;

@Getter
@AllArgsConstructor
public class HealthResponse {

    private String status;
    private String application;
    private String version;
    private Instant timestamp;
}
