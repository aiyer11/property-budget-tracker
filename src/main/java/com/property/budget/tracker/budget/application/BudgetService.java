package com.property.budget.tracker.budget.application;

import com.property.budget.tracker.budget.api.BudgetAllocationRequest;
import com.property.budget.tracker.budget.api.BudgetSummary;
import com.property.budget.tracker.budget.domain.BudgetAllocation;
import com.property.budget.tracker.budget.exceptions.BudgetAllocationNotFoundException;
import com.property.budget.tracker.budget.exceptions.DuplicateBudgetAllocationException;
import com.property.budget.tracker.budget.persistance.BudgetAllocationRepository;
import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;

import org.springframework.stereotype.Service;

@Service
public class BudgetService {

    private final BudgetAllocationRepository budgetAllocationRepository;
    private final CategoryLookup categoryLookup;

    public BudgetService(
            BudgetAllocationRepository budgetAllocationRepository, CategoryLookup categoryLookup) {
        this.budgetAllocationRepository = budgetAllocationRepository;
        this.categoryLookup = categoryLookup;
    }

    public BudgetSummary createBudgetAllocation(BudgetAllocationRequest request) {
        CategorySummary categorySummary =
                categoryLookup.getCategorySummaryById(request.categoryId());
        BudgetAllocation allocation = new BudgetAllocation();
        allocation.setMonthStart(request.month().atDay(1));
        allocation.setCategoryId(request.categoryId());
        if (budgetAllocationRepository.existsByMonthStartAndCategoryId(
                allocation.getMonthStart(), allocation.getCategoryId())) {
            throw new DuplicateBudgetAllocationException(request.categoryId());
        }
        allocation.setPlannedAmount(request.plannedAmount());
        budgetAllocationRepository.save(allocation);
        return new BudgetSummary(categorySummary, request.plannedAmount());
    }

    public BudgetSummary updateBudgetAllocation(BudgetAllocationRequest request) {
        CategorySummary categorySummary =
                categoryLookup.getCategorySummaryById(request.categoryId());
        BudgetAllocation allocation =
                budgetAllocationRepository
                        .findByMonthStartAndCategoryId(
                                request.month().atDay(1), request.categoryId())
                        .orElseThrow(
                                () -> new BudgetAllocationNotFoundException(request.categoryId()));
        allocation.setPlannedAmount(request.plannedAmount());
        budgetAllocationRepository.save(allocation);
        return new BudgetSummary(categorySummary, request.plannedAmount());
    }
}
