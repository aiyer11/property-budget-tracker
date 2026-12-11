package com.property.budget.tracker.budget.application;

import com.property.budget.tracker.budget.api.BudgetAllocationRequest;
import com.property.budget.tracker.budget.api.BudgetSummary;
import com.property.budget.tracker.budget.domain.BudgetAllocation;
import com.property.budget.tracker.budget.exceptions.BudgetAllocationNotFoundException;
import com.property.budget.tracker.budget.exceptions.DuplicateBudgetAllocationException;
import com.property.budget.tracker.budget.exceptions.InvalidBudgetCategoryException;
import com.property.budget.tracker.budget.persistance.BudgetAllocationRepository;
import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;

import org.springframework.stereotype.Service;

import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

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
                categoryLookup
                        .getCategorySummaryById(request.categoryId())
                        .orElseThrow(
                                () -> new InvalidBudgetCategoryException(request.categoryId()));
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
                categoryLookup
                        .getCategorySummaryById(request.categoryId())
                        .orElseThrow(
                                () -> new InvalidBudgetCategoryException(request.categoryId()));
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

    public List<BudgetSummary> getBudgetSummaryForMonth(YearMonth month) {
        List<BudgetAllocation> allocations =
                budgetAllocationRepository.findAllByMonthStart(month.atDay(1));
        return allocations.stream()
                .map(allocation -> {
                    Optional<CategorySummary> categorySummaryOptional =
                            categoryLookup.getCategorySummaryById(allocation.getCategoryId());
                    CategorySummary categorySummary =
                            categorySummaryOptional.orElseThrow(() ->
                                    new InvalidBudgetCategoryException(allocation.getCategoryId()));
                    return new BudgetSummary(categorySummary, allocation.getPlannedAmount());
                })
                .toList();
    }

    public void deleteBudgetAllocation(YearMonth month, Long categoryId) {
        BudgetAllocation allocation =
                budgetAllocationRepository
                        .findByMonthStartAndCategoryId(month.atDay(1), categoryId)
                        .orElseThrow(() -> new BudgetAllocationNotFoundException(categoryId));
        budgetAllocationRepository.delete(allocation);
    }
}
