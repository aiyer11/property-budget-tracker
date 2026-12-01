package com.property.budget.tracker.expenses.application;

import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.categories.application.CategoryService;
import com.property.budget.tracker.expenses.api.ExpenseResponse;
import com.property.budget.tracker.expenses.domain.Expense;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.ExpenseNotFoundException;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.ExpenseRepository;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import jakarta.transaction.Transactional;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final PaymentAccountRepository paymentAccountRepository;
    private final CategoryService categoryService;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            PaymentAccountRepository paymentAccountRepository,
            CategoryService categoryService) {
        this.expenseRepository = expenseRepository;
        this.paymentAccountRepository = paymentAccountRepository;
        this.categoryService = categoryService;
    }

    @Transactional
    public ExpenseResponse createExpense(
            LocalDate date,
            String description,
            Long categoryId,
            BigDecimal amount,
            Long paymentAccountId,
            String note) {

        CategorySummary category =
                categoryId == null ? null : categoryService.getCategorySummaryById(categoryId);
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(paymentAccountId)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(paymentAccountId));
        Expense expense = new Expense();
        expense.setDate(date);
        expense.setDescription(description);
        expense.setCategoryId(categoryId);
        expense.setAmount(amount);
        expense.setPaymentAccount(paymentAccount);
        expense.setNote(note);

        Expense savedExpense = expenseRepository.save(expense);

        return ExpenseResponse.from(savedExpense, category);
    }

    public Expense updateExpense(
            Long id,
            LocalDate date,
            String description,
            Long categoryId,
            BigDecimal amount,
            Long paymentAccountId,
            String note) {
        Expense expense =
                expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.setDate(date);
        expense.setDescription(description);
        expense.setCategoryId(categoryId);
        expense.setAmount(amount);

        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(paymentAccountId)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(paymentAccountId));

        expense.setPaymentAccount(paymentAccount);
        expense.setNote(note);

        return expenseRepository.save(expense);
    }

    public void deleteExpense(Long id) {
        Expense expense =
                expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expenseRepository.delete(expense);
    }

    public List<Expense> findAllByOrderByDateDesc() {
        return expenseRepository.findAllByOrderByDateDesc();
    }

    public List<Expense> findAllByOrderByPaymentAccount() {
        return expenseRepository.findAllByOrderByPaymentAccount();
    }

    public List<Expense> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end) {
        return expenseRepository.findByDateBetweenOrderByDateDesc(start, end);
    }

    public List<Expense> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId) {
        return expenseRepository.findByPaymentAccountIdOrderByDateDesc(paymentAccountId);
    }

    public List<Expense> findByCategoryIdOrderByDateDesc(Long categoryId) {
        return expenseRepository.findByCategoryIdOrderByDateDesc(categoryId);
    }
}
