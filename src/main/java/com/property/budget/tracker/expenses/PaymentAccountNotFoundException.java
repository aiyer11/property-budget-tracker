package com.property.budget.tracker.expenses;

public class PaymentAccountNotFoundException extends RuntimeException {

    public PaymentAccountNotFoundException(Long id) {
        super("Payment account not found with ID: " + id);
    }
}
