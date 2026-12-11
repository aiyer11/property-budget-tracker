package com.property.budget.tracker.budget.api;

import com.property.budget.tracker.budget.application.BudgetService;

import jakarta.validation.Valid;

import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.time.YearMonth;
import java.util.List;

@RestController
@RequestMapping("/api/budget")
public class BudgetController {

    private final BudgetService budgetService;

    public BudgetController(BudgetService budgetService) {
        this.budgetService = budgetService;
    }

    @PostMapping("/createBudgetAllocation")
    public ResponseEntity<BudgetSummary> createBudgetAllocation(
            @RequestBody @Valid BudgetAllocationRequest request) {
        BudgetSummary budgetSummary = budgetService.createBudgetAllocation(request);
        return ResponseEntity.status(HttpStatus.CREATED).body(budgetSummary);
    }

    @PostMapping("/updateBudgetAllocation")
    public ResponseEntity<BudgetSummary> updateBudgetAllocation(
            @RequestBody @Valid BudgetAllocationRequest request) {
        BudgetSummary budgetSummary = budgetService.updateBudgetAllocation(request);
        return ResponseEntity.ok(budgetSummary);
    }

    @GetMapping("/getBudgetSummaryForMonth")
    public ResponseEntity<List<BudgetSummary>> getBudgetSummaryForMonth(
            @RequestParam String month) {
        YearMonth yearMonth = YearMonth.parse(month);
        List<BudgetSummary> budgetSummaries = budgetService.getBudgetSummaryForMonth(yearMonth);
        return ResponseEntity.ok(budgetSummaries);
    }

    @PostMapping("/deleteBudgetAllocation")
    public ResponseEntity<Void> deleteBudgetAllocation(
            @RequestParam String month, @RequestParam Long categoryId) {
        YearMonth yearMonth = YearMonth.parse(month);
        budgetService.deleteBudgetAllocation(yearMonth, categoryId);
        return ResponseEntity.noContent().build();
    }
}
