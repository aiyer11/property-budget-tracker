package com.property.budget.tracker.expenses.exception;

public class PaymentAccountNotFoundException extends RuntimeException {

    public PaymentAccountNotFoundException(Long id) {
        super("Payment account not found with ID: " + id);
    }
}
