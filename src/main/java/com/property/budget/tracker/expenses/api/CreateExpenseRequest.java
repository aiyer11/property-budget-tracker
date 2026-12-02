package com.property.budget.tracker.expenses.api;

import jakarta.validation.constraints.Digits;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;

public record CreateExpenseRequest(
        @NotNull LocalDate date,
        @NotBlank @Size(max = 255) String description,
        @NotNull @Digits(integer = 12, fraction = 2) BigDecimal amount,
        @Positive Long categoryId,
        @NotNull @Positive Long paymentAccountId,
        @Size(max = 1000) String note) {}
