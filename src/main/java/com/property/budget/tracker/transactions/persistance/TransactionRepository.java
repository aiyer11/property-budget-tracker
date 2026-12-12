package com.property.budget.tracker.transactions.persistance;

import com.property.budget.tracker.transactions.domain.Transaction;

import org.springframework.data.jpa.repository.JpaRepository;

import java.time.LocalDate;
import java.util.List;

public interface TransactionRepository extends JpaRepository<Transaction, Long> {

    List<Transaction> findByCategoryId(Long categoryId);

    List<Transaction> findByCategoryIdAndDateBetween(
            Long categoryId, LocalDate startDate, LocalDate endDate);

    List<Transaction> findByDateBetween(LocalDate startDate, LocalDate endDate);

    List<Transaction> findByPaymentAccountId(Long paymentAccountId);
}
