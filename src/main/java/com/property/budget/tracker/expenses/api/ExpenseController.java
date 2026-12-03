package com.property.budget.tracker.expenses.api;

import com.property.budget.tracker.expenses.application.ExpenseService;

import jakarta.validation.Valid;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.LocalDate;
import java.util.List;

@RestController
@RequestMapping("/api/expenses")
public class ExpenseController {
    private final ExpenseService expenseService;

    public ExpenseController(ExpenseService expenseService) {
        this.expenseService = expenseService;
    }

    @PostMapping("/createExpense")
    public ResponseEntity<ExpenseResponse> createExpense(
            @Valid @RequestBody CreateExpenseRequest expenseRequest) {
        ExpenseResponse expenseResponse = expenseService.createExpense(expenseRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(expenseResponse);
    }

    @PostMapping("/createExpense/form")
    public ResponseEntity<ExpenseResponse> createExpenseFromParameters(
            @Valid @ParameterObject @ModelAttribute CreateExpenseRequest expenseRequest) {
        ExpenseResponse expenseResponse = expenseService.createExpense(expenseRequest);

        return ResponseEntity.status(HttpStatus.CREATED).body(expenseResponse);
    }

    @PostMapping("/updateExpense/{expenseId}")
    public ResponseEntity<ExpenseResponse> updateExpense(
            @PathVariable Long expenseId, @Valid @RequestBody UpdateExpenseRequest expenseRequest) {
        ExpenseResponse expenseResponse = expenseService.updateExpense(expenseId, expenseRequest);

        return ResponseEntity.status(HttpStatus.OK).body(expenseResponse);
    }

    @PostMapping("/deleteExpense/{expenseId}")
    public ResponseEntity<Void> deleteExpense(@PathVariable Long expenseId) {
        expenseService.deleteExpense(expenseId);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/findAllExpenses")
    public ResponseEntity<List<ExpenseResponse>> findAllExpenses() {
        return ResponseEntity.ok(expenseService.findAllByOrderByDateDesc());
    }

    @GetMapping("/findExpensesByPaymentAccount/{paymentAccountId}")
    public ResponseEntity<List<ExpenseResponse>> findExpensesByPaymentAccount(
            @PathVariable Long paymentAccountId) {
        return ResponseEntity.ok(
                expenseService.findByPaymentAccountIdOrderByDateDesc(paymentAccountId));
    }

    @GetMapping("/findExpensesByDateRange")
    public ResponseEntity<List<ExpenseResponse>> findExpensesByDateRange(
            @RequestParam("start") String startDate, @RequestParam("end") String endDate) {
        return ResponseEntity.ok(
                expenseService.findByDateBetweenOrderByDateDesc(
                        LocalDate.parse(startDate), LocalDate.parse(endDate)));
    }

    @GetMapping("/findExpensesByCategory/{categoryId}")
    public ResponseEntity<List<ExpenseResponse>> findExpensesByCategory(
            @PathVariable Long categoryId) {
        return ResponseEntity.ok(expenseService.findByCategoryIdOrderByDateDesc(categoryId));
    }
}
