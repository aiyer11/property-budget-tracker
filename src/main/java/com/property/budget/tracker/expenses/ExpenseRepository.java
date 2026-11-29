package com.property.budget.tracker.expenses;

import java.util.Date;
import java.util.List;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

@Repository
public interface ExpenseRepository extends JpaRepository<Expense, Long> {
    List<Expense> findAllByOrderByDateDesc();

    List<Expense> findAllByOrderByPaymentAccount();

    List<Expense> findByDateBetweenOrderByDateDesc(Date start, Date end);

    List<Expense> findByPaymentAccountIdOrderByDateDesc(Long paymentAccountId);

    List<Expense> findByCategoryIdOrderByDateDesc(Long categoryId);
}
