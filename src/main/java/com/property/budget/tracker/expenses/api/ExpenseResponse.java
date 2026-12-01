package com.property.budget.tracker.expenses.api;

import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.expenses.domain.Expense;

import java.math.BigDecimal;
import java.time.LocalDate;

public record ExpenseResponse(
        Long id,
        LocalDate date,
        String description,
        BigDecimal amount,
        CategorySummary category,
        PaymentAccountSummary paymentAccount,
        String note) {
    public static ExpenseResponse from(Expense expense, CategorySummary categorySummary) {

        PaymentAccountSummary paymentAccountSummary =
                new PaymentAccountSummary(
                        expense.getPaymentAccount().getId(), expense.getPaymentAccount().getName());

        return new ExpenseResponse(
                expense.getId(),
                expense.getDate(),
                expense.getDescription(),
                expense.getAmount(),
                categorySummary,
                paymentAccountSummary,
                expense.getNote());
    }
}
