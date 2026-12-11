package com.property.budget.tracker.budget.exceptions;

public class InvalidBudgetCategoryException extends RuntimeException {
    public InvalidBudgetCategoryException(Long categoryId) {
        super("Invalid budget category ID: " + categoryId);
    }
}
