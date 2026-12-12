package com.property.budget.tracker.transactions.exception;

public class InvalidTransactionPaymentAccountException extends RuntimeException {

    public InvalidTransactionPaymentAccountException(Long paymentAccountId) {
        super("Invalid transaction payment account with id: " + paymentAccountId);
    }
}
