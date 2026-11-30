package com.property.budget.tracker.expenses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.property.budget.tracker.exceptions.ExpenseNotFoundException;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.Date;
import java.util.List;
import java.util.Optional;

class ExpenseServiceTest {

    private ExpenseRepository expenseRepository;
    private ExpenseService expenseService;

    @BeforeEach
    void setUp() {
        expenseRepository = mock(ExpenseRepository.class);
        expenseService = new ExpenseService(expenseRepository);
    }

    @Test
    void testCreateExpense() {
        Date date = new Date();
        PaymentAccount paymentAccount = new PaymentAccount();
        when(expenseRepository.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        Expense result =
                expenseService.createExpense(
                        date, "Groceries", 2L, 45.50, paymentAccount, "Weekly shop");

        assertEquals(date, result.getDate());
        assertEquals("Groceries", result.getDescription());
        assertEquals(2L, result.getCategoryId());
        assertEquals(45.50, result.getAmount());
        assertSame(paymentAccount, result.getPaymentAccount());
        assertEquals("Weekly shop", result.getNote());
        verify(expenseRepository).save(result);
    }

    @Test
    void testUpdateExpense() {
        Date date = new Date();
        PaymentAccount paymentAccount = new PaymentAccount();
        Expense expense = new Expense();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result =
                expenseService.updateExpense(
                        1L, date, "Rent", 3L, 1200.00, paymentAccount, "November rent");

        assertSame(expense, result);
        assertEquals(date, result.getDate());
        assertEquals("Rent", result.getDescription());
        assertEquals(3L, result.getCategoryId());
        assertEquals(1200.00, result.getAmount());
        assertSame(paymentAccount, result.getPaymentAccount());
        assertEquals("November rent", result.getNote());
        verify(expenseRepository).findById(1L);
        verify(expenseRepository).save(expense);
    }

    @Test
    void updateMissingExpenseThrows() {
        when(expenseRepository.findById(7L)).thenReturn(Optional.empty());

        ExpenseNotFoundException exception =
                assertThrows(
                        ExpenseNotFoundException.class,
                        () ->
                                expenseService.updateExpense(
                                        7L,
                                        new Date(),
                                        "Rent",
                                        3L,
                                        1200.00,
                                        new PaymentAccount(),
                                        null));

        assertEquals("Expense not found with id: 7", exception.getMessage());
    }

    @Test
    void testDeleteExpense() {
        Expense expense = new Expense();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        expenseService.deleteExpense(1L);

        verify(expenseRepository).findById(1L);
        verify(expenseRepository).delete(expense);
    }

    @Test
    void deleteMissingExpenseThrows() {
        when(expenseRepository.findById(7L)).thenReturn(Optional.empty());

        ExpenseNotFoundException exception =
                assertThrows(
                        ExpenseNotFoundException.class, () -> expenseService.deleteExpense(7L));

        assertEquals("Expense not found with id: 7", exception.getMessage());
    }

    @Test
    void testFindAllByOrderByDateDesc() {
        List<Expense> expenses = List.of(new Expense());
        when(expenseRepository.findAllByOrderByDateDesc()).thenReturn(expenses);

        assertSame(expenses, expenseService.findAllByOrderByDateDesc());

        verify(expenseRepository).findAllByOrderByDateDesc();
    }

    @Test
    void testFindAllByOrderByPaymentAccount() {
        List<Expense> expenses = List.of(new Expense());
        when(expenseRepository.findAllByOrderByPaymentAccount()).thenReturn(expenses);

        assertSame(expenses, expenseService.findAllByOrderByPaymentAccount());

        verify(expenseRepository).findAllByOrderByPaymentAccount();
    }

    @Test
    void testFindByDateBetweenOrderByDateDesc() {
        Date start = new Date(1_000L);
        Date end = new Date(2_000L);
        List<Expense> expenses = List.of(new Expense());
        when(expenseRepository.findByDateBetweenOrderByDateDesc(start, end)).thenReturn(expenses);

        assertSame(expenses, expenseService.findByDateBetweenOrderByDateDesc(start, end));

        verify(expenseRepository).findByDateBetweenOrderByDateDesc(start, end);
    }

    @Test
    void testFindByPaymentAccountIdOrderByDateDesc() {
        List<Expense> expenses = List.of(new Expense());
        when(expenseRepository.findByPaymentAccountIdOrderByDateDesc(4L)).thenReturn(expenses);

        assertSame(expenses, expenseService.findByPaymentAccountIdOrderByDateDesc(4L));

        verify(expenseRepository).findByPaymentAccountIdOrderByDateDesc(4L);
    }

    @Test
    void testFindByCategoryIdOrderByDateDesc() {
        List<Expense> expenses = List.of(new Expense());
        when(expenseRepository.findByCategoryIdOrderByDateDesc(2L)).thenReturn(expenses);

        assertSame(expenses, expenseService.findByCategoryIdOrderByDateDesc(2L));

        verify(expenseRepository).findByCategoryIdOrderByDateDesc(2L);
    }
}
