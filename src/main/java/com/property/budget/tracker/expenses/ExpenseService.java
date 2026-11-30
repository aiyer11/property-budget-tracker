package com.property.budget.tracker.expenses;

import com.property.budget.tracker.exceptions.ExpenseNotFoundException;

import org.springframework.stereotype.Service;

import java.util.Date;
import java.util.List;

@Service
public class ExpenseService {

    private final ExpenseRepository expenseRepository;

    public ExpenseService(ExpenseRepository expenseRepository) {
        this.expenseRepository = expenseRepository;
    }

    public Expense createExpense(
            Date date,
            String description,
            Long categoryId,
            Double amount,
            PaymentAccount paymentAccount,
            String note) {
        Expense expense = new Expense();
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
            Date date,
            String description,
            Long categoryId,
            Double amount,
            PaymentAccount paymentAccount,
            String note) {
        Expense expense =
                expenseRepository.findById(id).orElseThrow(() -> new ExpenseNotFoundException(id));
        expense.setDate(date);
        expense.setDescription(description);
        expense.setCategoryId(categoryId);
        expense.setAmount(amount);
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

    public List<Expense> findByDateBetweenOrderByDateDesc(Date start, Date end) {
        return expenseRepository.findByDateBetweenOrderByDateDesc(start, end);
    }

    public List<Expense> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId) {
        return expenseRepository.findByPaymentAccountIdOrderByDateDesc(paymentAccountId);
    }

    public List<Expense> findByCategoryIdOrderByDateDesc(Long categoryId) {
        return expenseRepository.findByCategoryIdOrderByDateDesc(categoryId);
    }
}
