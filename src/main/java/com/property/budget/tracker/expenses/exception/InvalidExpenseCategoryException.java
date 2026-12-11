package com.property.budget.tracker.expenses.exception;

public class InvalidExpenseCategoryException extends RuntimeException {
    public InvalidExpenseCategoryException(Long categoryId) {
        super("Invalid expense category ID: " + categoryId);
    }
}
