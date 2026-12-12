package com.property.budget.tracker.transactions.api;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionRequest(
        @NotNull LocalDate date,
        @NotNull String description,
        @NotNull @Positive BigDecimal amount,
        @NotNull @Positive Long categoryId,
        @NotNull @Positive Long paymentAccountId,
        String note) {}
