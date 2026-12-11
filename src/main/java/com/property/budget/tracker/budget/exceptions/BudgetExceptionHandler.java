package com.property.budget.tracker.budget.exceptions;

import org.springframework.http.HttpStatus;
import org.springframework.http.ProblemDetail;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.ExceptionHandler;
import org.springframework.web.bind.annotation.RestControllerAdvice;
import org.springframework.web.servlet.mvc.method.annotation.ResponseEntityExceptionHandler;

@RestControllerAdvice("com.property.budget.tracker.budget.api")
public class BudgetExceptionHandler extends ResponseEntityExceptionHandler {

    @ExceptionHandler(BudgetAllocationNotFoundException.class)
    public ResponseEntity<ProblemDetail> handleBudgetAllocationNotFound(
            BudgetAllocationNotFoundException ex) {
        return problem(HttpStatus.NOT_FOUND, "Budget Allocation Not Found", ex.getMessage());
    }

    @ExceptionHandler(DuplicateBudgetAllocationException.class)
    public ResponseEntity<ProblemDetail> handleDuplicateBudgetAllocation(
            DuplicateBudgetAllocationException ex) {
        return problem(HttpStatus.CONFLICT, "Duplicate Budget Allocation", ex.getMessage());
    }

    @ExceptionHandler(InvalidBudgetCategoryException.class)
    public ResponseEntity<ProblemDetail> handleInvalidBudgetCategory(
            InvalidBudgetCategoryException ex) {
        return problem(HttpStatus.BAD_REQUEST, "Invalid Budget Category", ex.getMessage());
    }

    private ResponseEntity<ProblemDetail> problem(HttpStatus status, String title, String detail) {
        ProblemDetail body = ProblemDetail.forStatusAndDetail(status, detail);
        body.setTitle(title);
        return ResponseEntity.status(status).body(body);
    }
}
