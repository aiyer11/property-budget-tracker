package com.property.budget.tracker.transactions.application;

import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.expenses.api.PaymentAccountLookup;
import com.property.budget.tracker.transactions.api.TransactionRequest;
import com.property.budget.tracker.transactions.api.TransactionSummary;
import com.property.budget.tracker.transactions.domain.Transaction;
import com.property.budget.tracker.transactions.exception.InvalidTransactionCategoryException;
import com.property.budget.tracker.transactions.exception.InvalidTransactionPaymentAccountException;
import com.property.budget.tracker.transactions.exception.TransactionNotFoundException;
import com.property.budget.tracker.transactions.persistance.TransactionRepository;

import org.springframework.stereotype.Service;

@Service
public class TransactionService {

    private final TransactionRepository transactionRepository;
    private final CategoryLookup categoryLookup;
    private final PaymentAccountLookup paymentAccountLookup;

    public TransactionService(
            TransactionRepository transactionRepository,
            CategoryLookup categoryLookup,
            PaymentAccountLookup paymentAccountLookup) {
        this.transactionRepository = transactionRepository;
        this.categoryLookup = categoryLookup;
        this.paymentAccountLookup = paymentAccountLookup;
    }

    public TransactionSummary createTransaction(TransactionRequest transaction) {
        Transaction transactionEntity = new Transaction();
        transactionEntity.setAmount(transaction.amount());
        transactionEntity.setDescription(transaction.description());
        Long categoryId =
                categoryLookup
                        .getCategorySummaryById(transaction.categoryId())
                        .orElseThrow(() ->
                                new InvalidTransactionCategoryException(transaction.categoryId()))
                        .id();
        transactionEntity.setCategoryId(categoryId);
        transactionEntity.setDate(transaction.date());
        Long paymentAccountId =
                paymentAccountLookup
                        .getPaymentAccountSummaryById(transaction.paymentAccountId())
                        .orElseThrow(() ->
                                new InvalidTransactionPaymentAccountException(
                                        transaction.paymentAccountId()))
                        .id();
        transactionEntity.setPaymentAccountId(paymentAccountId);
        transactionRepository.save(transactionEntity);

        return new TransactionSummary(
                transactionEntity.getId(),
                transactionEntity.getDate(),
                transactionEntity.getDescription(),
                transactionEntity.getAmount(),
                transactionEntity.getCategoryId(),
                transactionEntity.getPaymentAccountId(),
                transactionEntity.getNote());
    }

    public TransactionSummary updateTransaction(
            Long transactionId, TransactionRequest transaction) {
        Transaction transactionEntity =
                transactionRepository
                        .findById(transactionId)
                        .orElseThrow(() -> new TransactionNotFoundException(transactionId));
        transactionEntity.setAmount(transaction.amount());
        transactionEntity.setDescription(transaction.description());
        Long categoryId =
                categoryLookup
                        .getCategorySummaryById(transaction.categoryId())
                        .orElseThrow(() ->
                                new InvalidTransactionCategoryException(transaction.categoryId()))
                        .id();
        transactionEntity.setCategoryId(categoryId);
        transactionEntity.setDate(transaction.date());
        Long paymentAccountId =
                paymentAccountLookup
                        .getPaymentAccountSummaryById(transaction.paymentAccountId())
                        .orElseThrow(() ->
                                new InvalidTransactionPaymentAccountException(
                                        transaction.paymentAccountId()))
                        .id();
        transactionEntity.setPaymentAccountId(paymentAccountId);
        transactionRepository.save(transactionEntity);

        return new TransactionSummary(
                transactionEntity.getId(),
                transactionEntity.getDate(),
                transactionEntity.getDescription(),
                transactionEntity.getAmount(),
                transactionEntity.getCategoryId(),
                transactionEntity.getPaymentAccountId(),
                transactionEntity.getNote());
    }

    public void deleteTransaction(Long transactionId) {
        Transaction transactionEntity =
                transactionRepository
                        .findById(transactionId)
                        .orElseThrow(() -> new TransactionNotFoundException(transactionId));
        transactionRepository.delete(transactionEntity);
    }
}
