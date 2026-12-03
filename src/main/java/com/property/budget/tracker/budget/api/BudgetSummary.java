package com.property.budget.tracker.budget.api;

import com.property.budget.tracker.categories.api.CategorySummary;

import java.math.BigDecimal;

// Todo: Add actual amount and remaining amount to the summary after transactions module is in place
public record BudgetSummary(CategorySummary categorySummary, BigDecimal plannedAmount) {}
