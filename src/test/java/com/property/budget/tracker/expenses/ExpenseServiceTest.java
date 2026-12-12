package com.property.budget.tracker.expenses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

import com.property.budget.tracker.categories.api.CategoryLookup;
import com.property.budget.tracker.categories.api.CategorySummary;
import com.property.budget.tracker.expenses.api.CreateExpenseRequest;
import com.property.budget.tracker.expenses.api.ExpenseResponse;
import com.property.budget.tracker.expenses.api.PaymentAccountSummary;
import com.property.budget.tracker.expenses.api.UpdateExpenseRequest;
import com.property.budget.tracker.expenses.application.ExpenseService;
import com.property.budget.tracker.expenses.domain.Expense;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.ExpenseNotFoundException;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.ExpenseRepository;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.openapitools.jackson.nullable.JsonNullable;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

class ExpenseServiceTest {

    private ExpenseRepository expenseRepository;
    private ExpenseService expenseService;
    private CategoryLookup categoryLookup;
    private PaymentAccountRepository paymentAccountRepository;

    @BeforeEach
    void setUp() {
        expenseRepository = mock(ExpenseRepository.class);
        paymentAccountRepository = mock(PaymentAccountRepository.class);
        categoryLookup = mock(CategoryLookup.class);
        expenseService =
                new ExpenseService(expenseRepository, paymentAccountRepository, categoryLookup);
    }

    @Test
    void testCreateExpense() {
        LocalDate date = LocalDate.of(2023, 11, 1);
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Bank Account", true);
        Optional<CategorySummary> category =
                Optional.ofNullable(new CategorySummary(2L, "Groceries", "EXPENSE"));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(category);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(expenseRepository.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse result =
                expenseService.createExpense(
                        new CreateExpenseRequest(
                                date,
                                "Groceries",
                                BigDecimal.valueOf(45.50),
                                2L,
                                1L,
                                "Weekly shop"));

        assertEquals(date, result.date());
        assertEquals("Groceries", result.description());
        assertEquals(BigDecimal.valueOf(45.50), result.amount());
        assertEquals(category, Optional.of(result.category()));
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        assertEquals("Weekly shop", result.note());
        verify(categoryLookup).getCategorySummaryById(2L);
        verify(paymentAccountRepository).findById(1L);
        verify(expenseRepository).save(any(Expense.class));
    }

    @Test
    void testCreateWithoutCategoryReturnsNullCategory() {
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Bank Account", true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(expenseRepository.save(any(Expense.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        ExpenseResponse result =
                expenseService.createExpense(
                        new CreateExpenseRequest(
                                LocalDate.of(2023, 11, 1),
                                "Groceries",
                                BigDecimal.valueOf(45.50),
                                null,
                                1L,
                                null));

        assertNull(result.category());
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        verifyNoInteractions(categoryLookup);
    }

    @Test
    void testCreateMissingPaymentAccountThrowsNotFound() {
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () ->
                                expenseService.createExpense(
                                        new CreateExpenseRequest(
                                                LocalDate.of(2023, 11, 1),
                                                "Groceries",
                                                BigDecimal.valueOf(45.50),
                                                null,
                                                7L,
                                                null)));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
        verify(expenseRepository, never()).save(any(Expense.class));
    }

    @Test
    void testUpdateExpense() {
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Bank Account", true);
        Optional<CategorySummary> category =
                Optional.of(new CategorySummary(3L, "Housing", "EXPENSE"));
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(categoryLookup.getCategorySummaryById(3L)).thenReturn(category);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(categoryLookup.getCategorySummaryById(3L)).thenReturn(category);
        Expense expense = expenseWithCategory(2L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));

        LocalDate date = LocalDate.of(2023, 11, 1);
        ExpenseResponse result =
                expenseService.updateExpense(
                        1L,
                        new UpdateExpenseRequest(
                                JsonNullable.of(date),
                                JsonNullable.of("Rent"),
                                JsonNullable.of(BigDecimal.valueOf(1200.00)),
                                JsonNullable.of(3L),
                                JsonNullable.of(1L),
                                JsonNullable.of("November rent")));

        assertEquals(date, result.date());
        assertEquals("Rent", result.description());
        assertEquals(3L, result.category().id());
        assertEquals(BigDecimal.valueOf(1200.00), result.amount());
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        assertEquals("November rent", result.note());
        verify(expenseRepository).findById(1L);
        verify(paymentAccountRepository).findById(1L);
    }

    @Test
    void testUpdateWithUndefinedFieldsPreservesExistingValues() {
        Expense expense = expenseWithCategory(2L);
        Optional<CategorySummary> category =
                Optional.of(new CategorySummary(2L, "Groceries", "EXPENSE"));
        when(paymentAccountRepository.findById(1L))
                .thenReturn(Optional.of(new PaymentAccount(1L, "Bank Account", true)));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(category);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(category);

        ExpenseResponse result =
                expenseService.updateExpense(
                        1L,
                        new UpdateExpenseRequest(
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined()));

        assertEquals(expense.getDate(), result.date());
        assertEquals(expense.getDescription(), result.description());
        assertEquals(expense.getAmount(), result.amount());
        assertEquals(category, Optional.of(result.category()));
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        assertEquals(expense.getNote(), result.note());
    }

    @Test
    void testUpdateNullNoteClearsExistingNote() {
        Expense expense = expenseWithCategory(2L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(categoryLookup.getCategorySummaryById(2L))
                .thenReturn(Optional.of(new CategorySummary(2L, "Groceries", "EXPENSE")));

        ExpenseResponse result =
                expenseService.updateExpense(
                        1L,
                        new UpdateExpenseRequest(
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.undefined(),
                                JsonNullable.of(null)));

        assertNull(result.note());
    }

    @Test
    void testUpdateMissingPaymentAccountThrowsNotFound() {
        Expense expense = expenseWithCategory(2L);
        when(expenseRepository.findById(1L)).thenReturn(Optional.of(expense));
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () ->
                                expenseService.updateExpense(
                                        1L,
                                        new UpdateExpenseRequest(
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.of(7L),
                                                JsonNullable.undefined())));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
        assertEquals(1L, expense.getPaymentAccount().getId());
    }

    @Test
    void testUpdateMissingExpenseThrowsNotFound() {
        when(expenseRepository.findById(7L)).thenReturn(Optional.empty());

        ExpenseNotFoundException exception =
                assertThrows(
                        ExpenseNotFoundException.class,
                        () ->
                                expenseService.updateExpense(
                                        7L,
                                        new UpdateExpenseRequest(
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined(),
                                                JsonNullable.undefined())));

        assertEquals("Expense not found with id: 7", exception.getMessage());
        verifyNoInteractions(paymentAccountRepository, categoryLookup);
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
    void testDeleteMissingExpenseThrowsNotFound() {
        when(expenseRepository.findById(7L)).thenReturn(Optional.empty());

        ExpenseNotFoundException exception =
                assertThrows(
                        ExpenseNotFoundException.class, () -> expenseService.deleteExpense(7L));

        assertEquals("Expense not found with id: 7", exception.getMessage());
    }

    @Test
    void testFindAllByOrderByDateDesc() {
        assertMappedResult(
                expenseRepository::findAllByOrderByDateDesc,
                () -> expenseService.findAllByOrderByDateDesc());

        verify(expenseRepository).findAllByOrderByDateDesc();
    }

    @Test
    void testFindAllByOrderByPaymentAccount() {
        assertMappedResult(
                expenseRepository::findAllByOrderByPaymentAccount,
                () -> expenseService.findAllByOrderByPaymentAccount());

        verify(expenseRepository).findAllByOrderByPaymentAccount();
    }

    @Test
    void testFindByDateBetweenOrderByDateDesc() {
        LocalDate start = LocalDate.of(2023, 1, 1);
        LocalDate end = LocalDate.of(2023, 12, 31);
        Expense expense = expenseWithCategory(2L);
        Optional<CategorySummary> category =
                Optional.of(new CategorySummary(2L, "Groceries", "EXPENSE"));
        when(expenseRepository.findByDateBetweenOrderByDateDesc(start, end))
                .thenReturn(List.of(expense));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(category);

        List<ExpenseResponse> result = expenseService.findByDateBetweenOrderByDateDesc(start, end);

        assertMappedExpense(result.get(0), category);
        verify(expenseRepository).findByDateBetweenOrderByDateDesc(start, end);
    }

    @Test
    void testFindByPaymentAccountIdOrderByDateDesc() {
        assertMappedResult(
                () -> expenseRepository.findByPaymentAccountIdOrderByDateDesc(4L),
                () -> expenseService.findByPaymentAccountIdOrderByDateDesc(4L));

        verify(expenseRepository).findByPaymentAccountIdOrderByDateDesc(4L);
    }

    @Test
    void testFindByCategoryIdOrderByDateDesc() {
        assertMappedResult(
                () -> expenseRepository.findByCategoryIdOrderByDateDesc(2L),
                () -> expenseService.findByCategoryIdOrderByDateDesc(2L));

        verify(expenseRepository).findByCategoryIdOrderByDateDesc(2L);
    }

    private void assertMappedResult(
            java.util.function.Supplier<List<Expense>> repositoryCall,
            java.util.function.Supplier<List<ExpenseResponse>> serviceCall) {
        Expense expense = expenseWithCategory(2L);
        Optional<CategorySummary> category =
                Optional.of(new CategorySummary(2L, "Groceries", "EXPENSE"));
        when(repositoryCall.get()).thenReturn(List.of(expense));
        when(categoryLookup.getCategorySummaryById(2L)).thenReturn(category);

        List<ExpenseResponse> result = serviceCall.get();

        assertEquals(1, result.size());
        assertMappedExpense(result.get(0), category);
    }

    private void assertMappedExpense(ExpenseResponse result, Optional<CategorySummary> category) {
        assertEquals(5L, result.id());
        assertEquals(LocalDate.of(2023, 11, 1), result.date());
        assertEquals("Coffee", result.description());
        assertEquals(BigDecimal.valueOf(4.50), result.amount());
        assertEquals(category.orElse(null), result.category());
        assertEquals(new PaymentAccountSummary(1L, "Bank Account"), result.paymentAccount());
        assertEquals("Morning coffee", result.note());
    }

    private Expense expenseWithCategory(Long categoryId) {
        Expense expense = new Expense();
        expense.setId(5L);
        expense.setDate(LocalDate.of(2023, 11, 1));
        expense.setDescription("Coffee");
        expense.setCategoryId(categoryId);
        expense.setAmount(BigDecimal.valueOf(4.50));
        expense.setPaymentAccount(new PaymentAccount(1L, "Bank Account", true));
        expense.setNote("Morning coffee");
        return expense;
    }
}
