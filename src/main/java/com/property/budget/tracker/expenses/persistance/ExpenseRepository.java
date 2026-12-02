package com.property.budget.tracker.expenses.persistance;

import com.property.budget.tracker.expenses.domain.Expense;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByDateDesc();

    List<Expense> findAllByOrderByPaymentAccount();

    List<Expense> findByDateBetweenOrderByDateDesc(LocalDate start, LocalDate end);

    List<Expense> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId);

    List<Expense> findByCategoryIdOrderByDateDesc(Long categoryId);
}
