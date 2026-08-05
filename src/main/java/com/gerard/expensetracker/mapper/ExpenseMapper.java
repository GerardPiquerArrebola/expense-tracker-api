package com.gerard.expensetracker.mapper;

import com.gerard.expensetracker.dto.request.CreateExpenseRequest;
import com.gerard.expensetracker.dto.response.ExpenseResponse;
import com.gerard.expensetracker.entity.Expense;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ExpenseMapper {

    @Mapping(target = "id", ignore = true)
    @Mapping(target = "createdAt", ignore = true)
    @Mapping(target = "updatedAt", ignore = true)
    Expense toEntity(CreateExpenseRequest request);

    ExpenseResponse toResponse(Expense expense);
}
