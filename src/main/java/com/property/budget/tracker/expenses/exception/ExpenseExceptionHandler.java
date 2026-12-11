package com.property.budget.tracker.expenses.exception;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice("com.property.budget.tracker.expenses.api")
public class ExpenseExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(ExpenseNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleExpenseNotFound(ExpenseNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Expense not found", ex.getMessage());
    }

    @ExceptionHandler(PaymentAccountNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePaymentAccountNotFound(
            PaymentAccountNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Payment account not found", ex.getMessage());
    }

    @ExceptionHandler(InvalidExpenseCategoryException.class)
    public ResponseEntity<ProblemDetail> handleInvalidExpenseCategory(
            InvalidExpenseCategoryException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid expense category", ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        return ResponseEntity.status(status).body(body);
    }
}
