package com.property.budget.tracker.expenses.application;

import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.expenses.api.CreateExpenseRequest;
import com.property.budget.tracker.expenses.api.ExpenseResponse;
import com.property.budget.tracker.expenses.api.UpdateExpenseRequest;
import com.property.budget.tracker.expenses.domain.Expense;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.ExpenseNotFoundException;
import com.property.budget.tracker.expenses.exception.InvalidExpenseCategoryException;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.ExpenseRepository;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final PaymentAccountRepository paymentAccountRepository;
    private final CategoryLookup categoryLookup;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            PaymentAccountRepository paymentAccountRepository,
            CategoryLookup categoryLookup) {
        this.expenseRepository = expenseRepository;
        this.paymentAccountRepository = paymentAccountRepository;
        this.categoryLookup = categoryLookup;
    }

    @Transactional
    public ExpenseResponse createExpense(CreateExpenseRequest request) {

        CategorySummary category =
                request.categoryId() == null
                        ? null
                        : categoryLookup
                                .getCategorySummaryById(request.categoryId())
                                .orElseThrow(() ->
                                        new InvalidExpenseCategoryException(request.categoryId()));
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(request.paymentAccountId())
                        .orElseThrow(() ->
                                new PaymentAccountNotFoundException(request.paymentAccountId()));
        Expense expense = new Expense();
        expense.setDate(request.date());
        expense.setDescription(request.description());
        expense.setCategoryId(request.categoryId());
        expense.setAmount(request.amount());
        expense.setPaymentAccount(paymentAccount);
        expense.setNote(request.note());

        Expense savedExpense = expenseRepository.save(expense);

        return ExpenseResponse.from(savedExpense, category);
    }

    @Transactional
    public ExpenseResponse updateExpense(Long expenseId, UpdateExpenseRequest request) {
        Expense expense =
                expenseRepository
                        .findById(expenseId)
                        .orElseThrow(() -> new ExpenseNotFoundException(expenseId));

        if (request.date().isPresent()) {
            expense.setDate(request.date().get());
        }
        if (request.description().isPresent()) {
            expense.setDescription(request.description().get());
        }
        if (request.amount().isPresent()) {
            expense.setAmount(request.amount().get());
        }
        if (request.paymentAccountId().isPresent()) {
            Long accountId = request.paymentAccountId().get();
            PaymentAccount account =
                    paymentAccountRepository
                            .findById(accountId)
                            .orElseThrow(() -> new PaymentAccountNotFoundException(accountId));
            expense.setPaymentAccount(account);
        }
        if (request.categoryId().isPresent()) {
            expense.setCategoryId(request.categoryId().get());
        }
        if (request.note().isPresent()) {
            expense.setNote(request.note().get());
        }

        Long categoryId = expense.getCategoryId();
        CategorySummary category =
                categoryId == null
                        ? null
                        : categoryLookup
                                .getCategorySummaryById(categoryId)
                                .orElseThrow(() -> new InvalidExpenseCategoryException(categoryId));

        return ExpenseResponse.from(expense, category);
    }

    public void deleteExpense(Long id) {
        Expense expense =
                expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.delete(expense);
    }

    public List<ExpenseResponse> findAllByOrderByDateDesc() {
        return mapToExpenseResponseList(expenseRepository.findAllByOrderByDateDesc());
    }

    public List<ExpenseResponse> findAllByOrderByPaymentAccount() {
        return mapToExpenseResponseList(expenseRepository.findAllByOrderByPaymentAccount());
    }

    public List<ExpenseResponse> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end) {
        return mapToExpenseResponseList(
                expenseRepository.findByDateBetweenOrderByDateDesc(start, end));
    }

    public List<ExpenseResponse> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId) {
        return mapToExpenseResponseList(
                expenseRepository.findByPaymentAccountIdOrderByDateDesc(paymentAccountId));
    }

    public List<ExpenseResponse> findByCategoryIdOrderByDateDesc(Long categoryId) {
        return mapToExpenseResponseList(
                expenseRepository.findByCategoryIdOrderByDateDesc(categoryId));
    }

    private List<ExpenseResponse> mapToExpenseResponseList(List<Expense> expenses) {
        return expenses.stream()
                .map(expense -> {
                    Long categoryId = expense.getCategoryId();
                    CategorySummary category =
                            categoryId == null
                                    ? null
                                    : categoryLookup
                                            .getCategorySummaryById(categoryId)
                                            .orElseThrow(() ->
                                                    new InvalidExpenseCategoryException(
                                                            categoryId));
                    return ExpenseResponse.from(expense, category);
                })
                .toList();
    }
}
