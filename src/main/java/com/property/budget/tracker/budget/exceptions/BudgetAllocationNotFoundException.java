package com.property.budget.tracker.budget.exceptions;

public class BudgetAllocationNotFoundException extends RuntimeException {

    public BudgetAllocationNotFoundException(Long categoryId) {
        super("Budget allocation not found for categoryId: " + categoryId);
    }
}
