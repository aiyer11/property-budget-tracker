package com.property.budget.tracker.budget.api;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.YearMonth;

public record BudgetAllocationRequest(
        @NotNull YearMonth month,
        @NotNull @Positive Long categoryId,
        @NotNull @Positive @Digits(integer = 10, fraction = 2) BigDecimal plannedAmount) {}
