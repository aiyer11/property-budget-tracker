package com.property.budget.tracker.exceptions;

import com.property.budget.tracker.categories.CategoryNotFoundException;
import com.property.budget.tracker.categories.DuplicateCategoryException;
import com.property.budget.tracker.categories.InvalidCategoryException;
import com.property.budget.tracker.expenses.PaymentAccountNotFoundException;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice
public class GlobalExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(CategoryNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleNotFound(CategoryNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Category not found", ex.getMessage());
    }

    @ExceptionHandler(PaymentAccountNotFoundException.class)
    public ResponseEntity<ProblemDetail> handlePaymentAccountNotFound(
            PaymentAccountNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Payment account not found", ex.getMessage());
    }

    @ExceptionHandler(InvalidCategoryException.class)
    public ResponseEntity<ProblemDetail> handleInvalidCategory(InvalidCategoryException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid category", ex.getMessage());
    }

    @ExceptionHandler(DuplicateCategoryException.class)
    public ResponseEntity<ProblemDetail> handleDuplicate(DuplicateCategoryException ex) {
        return problem(HttpStatus.CONFLICT, "Category already exists", ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        return ResponseEntity.status(status).body(body);
    }
}
