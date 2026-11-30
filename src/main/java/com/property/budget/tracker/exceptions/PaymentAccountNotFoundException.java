package com.property.budget.tracker.exceptions;

public class PaymentAccountNotFoundException extends RuntimeException {

    public PaymentAccountNotFoundException(Long id) {
        super("Payment account not found with ID: " + id);
    }
}
