package com.property.budget.tracker.transactions.api;

import java.math.BigDecimal;
import java.time.LocalDate;

public record TransactionSummary(
        Long id,
        LocalDate date,
        String description,
        BigDecimal amount,
        Long categoryId,
        Long paymentAccountId,
        String note) {}
