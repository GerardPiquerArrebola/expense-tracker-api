package com.gerard.expensetracker.service;

import com.gerard.expensetracker.dto.request.CreateExpenseRequest;
import com.gerard.expensetracker.dto.response.ExpenseResponse;

public interface ExpenseService {

    ExpenseResponse createExpense(CreateExpenseRequest request);
}
