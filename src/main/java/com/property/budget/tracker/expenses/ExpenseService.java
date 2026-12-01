package com.property.budget.tracker.expenses;

import com.property.budget.tracker.expenses.domain.Expense;
import com.property.budget.tracker.expenses.domain.ExpenseRepository;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.domain.PaymentAccountRepository;

import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;
    private final PaymentAccountRepository paymentAccountRepository;

    public ExpenseService(
            ExpenseRepository expenseRepository,
            PaymentAccountRepository paymentAccountRepository) {
        this.expenseRepository = expenseRepository;
        this.paymentAccountRepository = paymentAccountRepository;
    }

    public Expense createExpense(
            LocalDate date,
            String description,
            Long categoryId,
            BigDecimal amount,
            Long paymentAccountId,
            String note) {
        Expense expense = new Expense();

        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(paymentAccountId)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(paymentAccountId));

        expense.setDate(date);
        expense.setDescription(description);
        expense.setCategoryId(categoryId);
        expense.setAmount(amount);
        expense.setPaymentAccount(paymentAccount);
        expense.setNote(note);

        return expenseRepository.save(expense);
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
