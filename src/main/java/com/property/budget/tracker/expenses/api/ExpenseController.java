package com.property.budget.tracker.expenses.api;

import com.property.budget.tracker.categories.application.CategoryService;
import com.property.budget.tracker.expenses.application.ExpenseService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    @PostMapping("/createExpense")
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest expenseRequest) {
        ExpenseResponse expenseResponse =
                expenseService.createExpense(
                        expenseRequest.date(),
                        expenseRequest.description(),
                        expenseRequest.categoryId(),
                        expenseRequest.amount(),
                        expenseRequest.paymentAccountId(),
                        expenseRequest.note());

        return ResponseEntity.status(HttpStatus.CREATED).body(expenseResponse);
    }
}
