package com.property.budget.tracker.expenses.api;

import com.property.budget.tracker.categories.CategoryService;
import com.property.budget.tracker.expenses.ExpenseService;
import com.property.budget.tracker.expenses.domain.Expense;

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
    private final CategoryService categoryService;

    public ExpenseController(ExpenseService expenseService, CategoryService categoryService) {
        this.expenseService = expenseService;
        this.categoryService = categoryService;
    }

    @PostMapping("/createExpense")
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody ExpenseRequest expenseRequest) {
        Expense expense =
                expenseService.createExpense(
                        expenseRequest.date(),
                        expenseRequest.description(),
                        expenseRequest.categoryId(),
                        expenseRequest.amount(),
                        expenseRequest.paymentAccountId(),
                        expenseRequest.note());

        return ResponseEntity.status(HttpStatus.CREATED)
                .body(
                        ExpenseResponse.from(
                                expense,
                                categoryService.getCategorySummaryById(expense.getCategoryId())));
    }
}
