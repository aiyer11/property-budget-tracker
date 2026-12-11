package com.property.budget.tracker.budget;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.property.budget.tracker.budget.api.BudgetAllocationRequest;
import com.property.budget.tracker.budget.api.BudgetSummary;
import com.property.budget.tracker.budget.application.BudgetService;
import com.property.budget.tracker.budget.domain.BudgetAllocation;
import com.property.budget.tracker.budget.exceptions.BudgetAllocationNotFoundException;
import com.property.budget.tracker.budget.exceptions.DuplicateBudgetAllocationException;
import com.property.budget.tracker.budget.persistance.BudgetAllocationRepository;
import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.YearMonth;
import java.util.List;
import java.util.Optional;

class BudgetServiceTest {

    private BudgetAllocationRepository budgetAllocationRepository;
    private CategoryLookup categoryLookup;
    private BudgetService budgetService;

    @BeforeEach
    void setUp() {
        budgetAllocationRepository = mock(BudgetAllocationRepository.class);
        categoryLookup = mock(CategoryLookup.class);
        budgetService = new BudgetService(budgetAllocationRepository, categoryLookup);
    }

    @Test
    void testCreateBudgetAllocation() {
        YearMonth month = YearMonth.of(2026, 1);
        CategorySummary category = new CategorySummary(2L, "Housing", "EXPENSE");
        BudgetAllocationRequest request =
                new BudgetAllocationRequest(month, 2L, new BigDecimal("1500.00"));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(Optional.of(category));
        when(budgetAllocationRepository.existsByMonthStartAndCategoryId(
                        LocalDate.of(2026, 1, 1), 2L))
                .thenReturn(false);
        when(budgetAllocationRepository.save(any(BudgetAllocation.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        BudgetSummary result = budgetService.createBudgetAllocation(request);

        assertEquals(category, result.categorySummary());
        assertEquals(new BigDecimal("1500.00"), result.plannedAmount());
        verify(categoryLookup).getCategorySummaryById(2L);
        verify(budgetAllocationRepository)
                .existsByMonthStartAndCategoryId(LocalDate.of(2026, 1, 1), 2L);
        verify(budgetAllocationRepository).save(any(BudgetAllocation.class));
    }

    @Test
    void createDuplicateBudgetAllocationThrowsDuplicateBudgetAllocation() {
        BudgetAllocationRequest request =
                new BudgetAllocationRequest(YearMonth.of(2026, 1), 2L, new BigDecimal("1500.00"));
        when(categoryLookup.getCategorySummaryById(2L))
                .thenReturn(Optional.of(new CategorySummary(2L, "Housing", "EXPENSE")));
        when(budgetAllocationRepository.existsByMonthStartAndCategoryId(
                        LocalDate.of(2026, 1, 1), 2L))
                .thenReturn(true);

        DuplicateBudgetAllocationException exception =
                assertThrows(
                        DuplicateBudgetAllocationException.class,
                        () -> budgetService.createBudgetAllocation(request));

        assertEquals("Duplicate budget allocation for category ID: 2", exception.getMessage());
        verify(budgetAllocationRepository, never()).save(any(BudgetAllocation.class));
    }

    @Test
    void testUpdateBudgetAllocation() {
        YearMonth month = YearMonth.of(2026, 2);
        CategorySummary category = new CategorySummary(3L, "Utilities", "EXPENSE");
        BudgetAllocation allocation = new BudgetAllocation();
        allocation.setMonthStart(LocalDate.of(2026, 2, 1));
        allocation.setCategoryId(3L);
        allocation.setPlannedAmount(new BigDecimal("300.00"));
        when(categoryLookup.getCategorySummaryById(3L)).thenReturn(Optional.of(category));
        when(budgetAllocationRepository.findByMonthStartAndCategoryId(LocalDate.of(2026, 2, 1), 3L))
                .thenReturn(Optional.of(allocation));

        BudgetSummary result =
                budgetService.updateBudgetAllocation(
                        new BudgetAllocationRequest(month, 3L, new BigDecimal("350.00")));

        assertEquals(category, result.categorySummary());
        assertEquals(new BigDecimal("350.00"), result.plannedAmount());
        assertEquals(new BigDecimal("350.00"), allocation.getPlannedAmount());
        verify(budgetAllocationRepository).save(allocation);
    }

    @Test
    void updateMissingBudgetAllocationThrowsNotFound() {
        BudgetAllocationRequest request =
                new BudgetAllocationRequest(YearMonth.of(2026, 3), 7L, new BigDecimal("100.00"));
        when(categoryLookup.getCategorySummaryById(7L))
                .thenReturn(Optional.of(new CategorySummary(7L, "Other", "EXPENSE")));
        when(budgetAllocationRepository.findByMonthStartAndCategoryId(LocalDate.of(2026, 3, 1), 7L))
                .thenReturn(Optional.empty());

        BudgetAllocationNotFoundException exception =
                assertThrows(
                        BudgetAllocationNotFoundException.class,
                        () -> budgetService.updateBudgetAllocation(request));

        assertEquals("Budget allocation not found for categoryId: 7", exception.getMessage());
        verify(budgetAllocationRepository, never()).save(any(BudgetAllocation.class));
    }

    @Test
    void testGetBudgetSummaryForMonth() {
        YearMonth month = YearMonth.of(2026, 4);
        BudgetAllocation allocation1 = new BudgetAllocation();
        allocation1.setMonthStart(LocalDate.of(2026, 4, 1));
        allocation1.setCategoryId(1L);
        allocation1.setPlannedAmount(new BigDecimal("500.00"));

        BudgetAllocation allocation2 = new BudgetAllocation();
        allocation2.setMonthStart(LocalDate.of(2026, 4, 1));
        allocation2.setCategoryId(2L);
        allocation2.setPlannedAmount(new BigDecimal("800.00"));

        when(budgetAllocationRepository.findAllByMonthStart(LocalDate.of(2026, 4, 1)))
                .thenReturn(List.of(allocation1, allocation2));
        when(categoryLookup.getCategorySummaryById(1L))
                .thenReturn(Optional.of(new CategorySummary(1L, "Food", "EXPENSE")));
        when(categoryLookup.getCategorySummaryById(2L))
                .thenReturn(Optional.of(new CategorySummary(2L, "Transport", "EXPENSE")));

        List<BudgetSummary> summaries = budgetService.getBudgetSummaryForMonth(month);

        assertEquals(2, summaries.size());
        assertEquals(
                new BudgetSummary(
                        new CategorySummary(1L, "Food", "EXPENSE"), new BigDecimal("500.00")),
                summaries.get(0));
        assertEquals(
                new BudgetSummary(
                        new CategorySummary(2L, "Transport", "EXPENSE"), new BigDecimal("800.00")),
                summaries.get(1));
    }

    @Test
    void testGetBudgetSummaryForMonthWithNoAllocations() {
        YearMonth month = YearMonth.of(2026, 5);
        when(budgetAllocationRepository.findAllByMonthStart(LocalDate.of(2026, 5, 1)))
                .thenReturn(List.of());

        List<BudgetSummary> summaries = budgetService.getBudgetSummaryForMonth(month);

        assertEquals(0, summaries.size());
    }

    @Test
    void testDeleteBudgetAllocation() {
        YearMonth month = YearMonth.of(2026, 6);
        Long categoryId = 4L;
        BudgetAllocation allocation = new BudgetAllocation();
        allocation.setMonthStart(LocalDate.of(2026, 6, 1));
        allocation.setCategoryId(categoryId);
        allocation.setPlannedAmount(new BigDecimal("200.00"));

        when(budgetAllocationRepository.findByMonthStartAndCategoryId(
                        LocalDate.of(2026, 6, 1), categoryId))
                .thenReturn(Optional.of(allocation));

        budgetService.deleteBudgetAllocation(month, categoryId);

        verify(budgetAllocationRepository).delete(allocation);
    }

    @Test
    void deleteMissingBudgetAllocationThrowsNotFound() {
        YearMonth month = YearMonth.of(2026, 7);
        Long categoryId = 5L;

        when(budgetAllocationRepository.findByMonthStartAndCategoryId(
                        LocalDate.of(2026, 7, 1), categoryId))
                .thenReturn(Optional.empty());

        BudgetAllocationNotFoundException exception =
                assertThrows(
                        BudgetAllocationNotFoundException.class,
                        () -> budgetService.deleteBudgetAllocation(month, categoryId));

        assertEquals("Budget allocation not found for categoryId: 5", exception.getMessage());
        verify(budgetAllocationRepository, never()).delete(any(BudgetAllocation.class));
    }
}
