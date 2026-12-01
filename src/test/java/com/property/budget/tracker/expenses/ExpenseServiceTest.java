package com.property.budget.tracker.expenses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.categories.application.CategoryService;
import com.property.budget.tracker.expenses.api.ExpenseResponse;
import com.property.budget.tracker.expenses.api.PaymentAccountSummary;
import com.property.budget.tracker.expenses.application.ExpenseService;
import com.property.budget.tracker.expenses.domain.Expense;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.ExpenseNotFoundException;
import com.property.budget.tracker.expenses.persistance.ExpenseRepository;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class ExpenseServiceTest {

    private ExpenseRepository expenseRepository;
    private ExpenseService expenseService;
    private CategoryService categoryService;
    private PaymentAccountRepository paymentAccountRepository;

    @BeforeEach
    void setUp() {
        expenseRepository = mock(ExpenseRepository.class);
        paymentAccountRepository = mock(PaymentAccountRepository.class);
        categoryService = mock(CategoryService.class);
        expenseService =
                new ExpenseService(expenseRepository, paymentAccountRepository, categoryService);
    }

    @Test
    void testCreateExpense() {
        LocalDate date = LocalDate.of(2023, 11, 1);
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Bank Account", true);
        CategorySummary category = new CategorySummary(2L, "Groceries", "EXPENSE");
        when(categoryService.getCategorySummaryById(2L)).thenReturn(category);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(expenseRepository.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse result =
                expenseService.createExpense(
                        date, "Groceries", 2L, BigDecimal.valueOf(45.50), 1L, "Weekly shop");

        assertEquals(date, result.date());
        assertEquals("Groceries", result.description());
        assertEquals(BigDecimal.valueOf(45.50), result.amount());
        assertEquals(category, result.category());
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        assertEquals("Weekly shop", result.note());
        verify(categoryService).getCategorySummaryById(2L);
        verify(paymentAccountRepository).findById(1L);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void testUpdateExpense() {
        LocalDate date = LocalDate.of(2023, 11, 1);
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Bank Account", true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        Expense expense = new Expense();
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(expenseRepository.save(expense)).thenReturn(expense);

        Expense result =
                expenseService.updateExpense(
                        1L, date, "Rent", 3L, BigDecimal.valueOf(1200.00), 1L, "November rent");

        assertSame(expense, result);
        assertEquals(date, result.getDate());
        assertEquals("Rent", result.getDescription());
        assertEquals(3L, result.getCategoryId());
        assertEquals(BigDecimal.valueOf(1200.00), result.getAmount());
        assertSame(paymentAccount, result.getPaymentAccount());
        assertEquals("November rent", result.getNote());
        verify(expenseRepository).findById(1L);
        verify(paymentAccountRepository).findById(1L);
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
                                        LocalDate.now(),
                                        "Rent",
                                        3L,
                                        BigDecimal.valueOf(1200.00),
                                        1L,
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
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);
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
