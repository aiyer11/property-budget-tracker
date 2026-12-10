package com.property.budget.tracker.budget.exceptions;

public class DuplicateBudgetAllocationException extends RuntimeException {

    public DuplicateBudgetAllocationException(Long categoryId) {
        super("Duplicate budget allocation for category ID: " + categoryId);
    }
}
