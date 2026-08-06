package com.gerard.expensetracker.controller;

import java.math.BigDecimal;
import java.time.LocalDate;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.context.ActiveProfiles;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasItem;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.gerard.expensetracker.dto.request.CreateExpenseRequest;
import com.gerard.expensetracker.dto.request.UpdateExpenseRequest;
import com.gerard.expensetracker.entity.Expense;
import com.gerard.expensetracker.enums.ExpenseCategory;
import com.gerard.expensetracker.repository.ExpenseRepository;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
@ActiveProfiles("test")
class ExpenseControllerIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @Autowired
    private ExpenseRepository expenseRepository;

    // URLs
    private static final String BASE_URL = "/api/v1/expenses";
    private static final String EXPENSE_BY_ID_URL = BASE_URL + "/{id}";

    // Media Types
    private static final MediaType JSON = MediaType.APPLICATION_JSON;

    // Test data
    private static final String TITLE = "Lunch";
    private static final String UPDATED_TITLE = "Dinner";
    private static final String DESCRIPTION = "Lunch with colleagues";
    private static final String UPDATED_DESCRIPTION = "Updated description";

    private static final ExpenseCategory CATEGORY = ExpenseCategory.FOOD;

    private static final BigDecimal AMOUNT = new BigDecimal("12.50");
    private static final BigDecimal UPDATED_AMOUNT = new BigDecimal("25.00");

    private static final LocalDate EXPENSE_DATE = LocalDate.of(2026, 8, 5);
    private static final LocalDate UPDATED_EXPENSE_DATE = LocalDate.of(2026, 8, 6);

    private static final Long NON_EXISTING_ID = 999L;

    @DisplayName("Should create a new expense successfully")
    @Test
    void shouldCreateExpenseSuccessfully() throws Exception {
        // Arrange
        CreateExpenseRequest request = createExpenseRequest();

        // Act
        mockMvc.perform(
                        post(BASE_URL)
                                .contentType(JSON)
                                .content(toJson(request))
                )
                .andExpect(status().isCreated())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$.id").exists())
                .andExpect(jsonPath("$.title").value(TITLE))
                .andExpect(jsonPath("$.amount").value(AMOUNT.doubleValue()))
                .andExpect(jsonPath("$.category").value(CATEGORY.name()));

        // Assert
        final var expenses = expenseRepository.findAll();
        assertThat(expenses)
                .hasSize(1)
                .first()
                .satisfies(expense -> {
                    assertThat(expense.getTitle()).isEqualTo(TITLE);
                    assertThat(expense.getAmount()).isEqualByComparingTo(AMOUNT);
                    assertThat(expense.getCategory()).isEqualTo(CATEGORY);
                });
    }

    @DisplayName("Should get all expenses successfully")
    @Test
    void shouldGetAllExpensesSuccessfully() throws Exception {
        // Arrange
        saveExpense();

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
            .andExpect(status().isOk())
            .andExpect(content().contentTypeCompatibleWith(JSON))
            .andExpect(jsonPath("$").isArray())
            .andExpect(jsonPath("$[*].title").value(hasItem(TITLE)))
            .andExpect(jsonPath("$[*].category").value(hasItem(CATEGORY.name())));
    }

    @DisplayName("Should get expense by id successfully")
    @Test
    void shouldGetExpenseByIdSuccessfully() throws Exception {
        // Arrange
        final Expense expense = saveExpense();

        // Act & Assert
        mockMvc.perform(
                get(EXPENSE_BY_ID_URL, expense.getId())
        )
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(JSON))
        .andExpect(jsonPath("$.title").value(TITLE))
        .andExpect(jsonPath("$.category").value(CATEGORY.name()))
        .andExpect(jsonPath("$.id").value(expense.getId()));
    }

    @DisplayName("Should update expense successfully")
    @Test
    void shouldUpdateExpenseSuccessfully() throws Exception {
        // Arrange
        final Expense expense = saveExpense();
        final UpdateExpenseRequest request = updateExpenseRequest();

        // Act
        mockMvc.perform(
                put(EXPENSE_BY_ID_URL, expense.getId())
                        .contentType(JSON)
                        .content(toJson(request))
        )
        .andExpect(status().isOk())
        .andExpect(content().contentTypeCompatibleWith(JSON))
        .andExpect(jsonPath("$.title").value(UPDATED_TITLE))
        .andExpect(jsonPath("$.amount").value(UPDATED_AMOUNT.doubleValue()))
        .andExpect(jsonPath("$.description").value(UPDATED_DESCRIPTION))
        .andExpect(jsonPath("$.category").value(CATEGORY.name()))
        .andExpect(jsonPath("$.expenseDate").value(UPDATED_EXPENSE_DATE.toString()));

        // Assert
        final Expense updatedExpense = findExpense(expense.getId());
        assertUpdatedExpense(updatedExpense);
    }

    @DisplayName("Should return 404 when updating non existing expense")
    @Test
    void shouldReturn404WhenUpdatingNonExistingExpense() throws Exception {
        // Arrange
        final UpdateExpenseRequest request = updateExpenseRequest();

        // Act & Assert
        mockMvc.perform(
                put(EXPENSE_BY_ID_URL, NON_EXISTING_ID)
                        .contentType(JSON)
                        .content(toJson(request))
        )
        .andExpect(status().isNotFound());
    }

    @DisplayName("Should delete expense successfully")
    @Test
    void shouldDeleteExpenseSuccessfully() throws Exception {
        // Arrange
        final Expense expense = saveExpense();

        // Act
        mockMvc.perform(delete(EXPENSE_BY_ID_URL, expense.getId()))
                .andExpect(status().isNoContent());

        // Assert
        assertThat(expenseRepository.existsById(expense.getId())).isFalse();
    }

    @DisplayName("Should return 404 when deleting non existing expense")
    @Test
    void shouldReturn404WhenDeletingNonExistingExpense() throws Exception {
        // Arrange
        // Nothing to arrange

        // Act & Assert
        mockMvc.perform(delete(EXPENSE_BY_ID_URL, NON_EXISTING_ID))
                .andExpect(status().isNotFound());
    }

    @DisplayName("Should return 404 when getting non existing expense")
    @Test
    void shouldReturn404WhenGettingNonExistingExpense() throws Exception {
        // Arrange
        // Nothing to arrange

        // Act & Assert
        mockMvc.perform(get(EXPENSE_BY_ID_URL, NON_EXISTING_ID))
                .andExpect(status().isNotFound());
    }

    @DisplayName("Should return empty list when there are no expenses")
    @Test
    void shouldReturnEmptyListWhenNoExpensesExist() throws Exception {
        // Arrange
        // Database is empty

        // Act & Assert
        mockMvc.perform(get(BASE_URL))
                .andExpect(status().isOk())
                .andExpect(content().contentTypeCompatibleWith(JSON))
                .andExpect(jsonPath("$").isArray())
                .andExpect(jsonPath("$.length()").value(0));
    }

    private CreateExpenseRequest createExpenseRequest() {
        return CreateExpenseRequest.builder()
                .title(TITLE)
                .amount(AMOUNT)
                .category(CATEGORY)
                .expenseDate(EXPENSE_DATE)
                .description(DESCRIPTION)
                .build();
    }

    private UpdateExpenseRequest updateExpenseRequest() {
        return UpdateExpenseRequest.builder()
                .title(UPDATED_TITLE)
                .amount(UPDATED_AMOUNT)
                .category(CATEGORY)
                .expenseDate(UPDATED_EXPENSE_DATE)
                .description(UPDATED_DESCRIPTION)
                .build();
    }

    private Expense createExpenseEntity() {
        return Expense.builder()
                .title(TITLE)
                .amount(AMOUNT)
                .category(CATEGORY)
                .expenseDate(EXPENSE_DATE)
                .description(DESCRIPTION)
                .build();
    }

    private Expense saveExpense() {
        return expenseRepository.save(createExpenseEntity());
    }

    private Expense findExpense(Long id) {
        return expenseRepository.findById(id).orElseThrow();
    }

    private void assertUpdatedExpense(Expense expense) {
        assertThat(expense.getTitle()).isEqualTo(UPDATED_TITLE);
        assertThat(expense.getAmount()).isEqualByComparingTo(UPDATED_AMOUNT);
        assertThat(expense.getDescription()).isEqualTo(UPDATED_DESCRIPTION);
        assertThat(expense.getExpenseDate()).isEqualTo(UPDATED_EXPENSE_DATE);
        assertThat(expense.getCategory()).isEqualTo(CATEGORY);
    }

    private String toJson(Object object) throws Exception {
        return objectMapper.writeValueAsString(object);
    }
}