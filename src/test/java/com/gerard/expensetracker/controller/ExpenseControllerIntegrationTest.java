package com.gerard.expensetracker.controller;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gerard.expensetracker.dto.request.CreateExpenseRequest;
import com.gerard.expensetracker.entity.Expense;
import com.gerard.expensetracker.enums.ExpenseCategory;
import com.gerard.expensetracker.repository.ExpenseRepository;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.LocalDate;

import static org.assertj.core.api.Assertions.assertThat;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class ExpenseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExpenseRepository expenseRepository;

    @Test
    void shouldCreateExpenseSuccessfully() throws Exception {
        CreateExpenseRequest request = CreateExpenseRequest.builder()
                .title("Lunch")
                .amount(new BigDecimal("12.50"))
                .category(ExpenseCategory.FOOD)
                .expenseDate(LocalDate.of(2026, 8, 5))
                .description("Lunch with colleagues")
                .build();

        mockMvc.perform(
                post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        )
        .andExpect(status().isCreated())
        .andExpect(jsonPath("$.title").value("Lunch"))
        .andExpect(jsonPath("$.amount").value(12.50))
        .andExpect(jsonPath("$.category").value("FOOD"));

        assertThat(expenseRepository.findAll())
                .anyMatch(expense -> expense.getTitle().equals("Lunch")
                        && expense.getAmount().compareTo(new BigDecimal("12.50")) == 0);
    }

    @Test
    void shouldGetAllExpensesSuccessfully() throws Exception {
        CreateExpenseRequest request = CreateExpenseRequest.builder()
                .title("Lunch")
                .amount(new BigDecimal("12.50"))
                .category(ExpenseCategory.FOOD)
                .expenseDate(LocalDate.of(2026, 8, 5))
                .description("Lunch with colleagues")
                .build();

        mockMvc.perform(
                post("/api/v1/expenses")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request))
        );

        mockMvc.perform(
                get("/api/v1/expenses")
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$").isArray())
        .andExpect(jsonPath("$[0].title").value("Lunch"));
    }

    @Test
    void shouldGetExpenseByIdSuccessfully() throws Exception {
        Expense expense = expenseRepository.save(
                Expense.builder()
                        .title("Lunch")
                        .amount(new BigDecimal("12.50"))
                        .category(ExpenseCategory.FOOD)
                        .expenseDate(LocalDate.of(2026, 8, 5))
                        .description("Lunch with colleagues")
                        .build()
        );

        mockMvc.perform(
                get("/api/v1/expenses/{id}", expense.getId())
        )
        .andExpect(status().isOk())
        .andExpect(jsonPath("$.title").value("Lunch"))
        .andExpect(jsonPath("$.category").value("FOOD"));
    }
}