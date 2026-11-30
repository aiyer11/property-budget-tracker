package com.property.budget.tracker.expenses;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.Date;
import java.util.List;

public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByDateDesc();

    List<Expense> findAllByOrderByPaymentAccount();

    List<Expense> findByDateBetweenOrderByDateDesc(Date start, Date end);

    List<Expense> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId);

    List<Expense> findByCategoryIdOrderByDateDesc(Long categoryId);
}
