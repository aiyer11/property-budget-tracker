package com.property.budget.tracker.transactions.exception;

public class InvalidTransactionCategoryException extends RuntimeException {

    public InvalidTransactionCategoryException(Long categoryId) {
        super("Invalid transaction category with id: " + categoryId);
    }
}
