package com.property.budget.tracker.budget.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record BudgetAllocationRequest(LocalDate date, Long categoryId, BigDecimal plannedAmount) {}
