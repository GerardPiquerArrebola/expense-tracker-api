package com.gerard.expensetracker.service;

import com.gerard.expensetracker.dto.request.CreateExpenseRequest;
import com.gerard.expensetracker.dto.request.UpdateExpenseRequest;
import com.gerard.expensetracker.dto.response.ExpenseResponse;

import java.util.List;

public interface ExpenseService {

    ExpenseResponse createExpense(CreateExpenseRequest request);

    List<ExpenseResponse> findAllExpenses();

    ExpenseResponse findExpenseById(Long id);

    ExpenseResponse updateExpense(Long id, UpdateExpenseRequest request);

    void deleteExpense(Long id);
}
