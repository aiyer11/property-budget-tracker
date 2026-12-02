package com.property.budget.tracker.expenses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

import com.property.budget.tracker.expenses.api.PaymentAccountRequest;
import com.property.budget.tracker.expenses.api.PaymentAccountSummary;
import com.property.budget.tracker.expenses.application.PaymentAccountService;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.util.List;
import java.util.Optional;

class PaymentAccountServiceTest {

    private PaymentAccountRepository paymentAccountRepository;
    private PaymentAccountService paymentAccountService;

    @BeforeEach
    void setUp() {
        paymentAccountRepository = mock(PaymentAccountRepository.class);
        paymentAccountService = new PaymentAccountService(paymentAccountRepository);
    }

    @Test
    void testCreatePaymentAccount() {
        when(paymentAccountRepository.save(any(PaymentAccount.class)))
                .thenAnswer(invocation -> {
                    PaymentAccount paymentAccount = invocation.getArgument(0);
                    paymentAccount.setId(1L);
                    return paymentAccount;
                });

        PaymentAccountSummary result =
                paymentAccountService.createPaymentAccount(
                        new PaymentAccountRequest("Checking", true));

        assertEquals(new PaymentAccountSummary(1L, "Checking"), result);
        verify(paymentAccountRepository).save(any(PaymentAccount.class));
    }

    @Test
    void testUpdatePaymentAccount() {
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Checking", true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));

        PaymentAccountSummary result =
                paymentAccountService.updatePaymentAccount(
                        1L, new PaymentAccountRequest("Savings", false));

        assertEquals(new PaymentAccountSummary(1L, "Savings"), result);
        assertEquals("Savings", paymentAccount.getName());
        assertFalse(paymentAccount.isActive());
        verify(paymentAccountRepository).findById(1L);
        verify(paymentAccountRepository, never()).save(any(PaymentAccount.class));
    }

    @Test
    void testUpdateMissingPaymentAccountThrowsNotFound() {
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () ->
                                paymentAccountService.updatePaymentAccount(
                                        7L, new PaymentAccountRequest("Checking", true)));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
    }

    @Test
    void testDeactivatePaymentAccount() {
        PaymentAccount paymentAccount = new PaymentAccount(1L, "Checking", true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(paymentAccountRepository.save(paymentAccount)).thenReturn(paymentAccount);

        paymentAccountService.deactivatePaymentAccount(1L);

        assertFalse(paymentAccount.isActive());
        verify(paymentAccountRepository).save(paymentAccount);
    }

    @Test
    void testDeactivateMissingPaymentAccountThrowsNotFound() {
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () -> paymentAccountService.deactivatePaymentAccount(7L));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
    }

    @Test
    void testFindByIsActiveTrueOrderByNameAsc() {
        List<PaymentAccount> paymentAccounts =
                List.of(
                        new PaymentAccount(1L, "Checking", true),
                        new PaymentAccount(2L, "Savings", true));
        when(paymentAccountRepository.findByIsActiveTrueOrderByNameAsc())
                .thenReturn(paymentAccounts);

        assertEquals(
                List.of(
                        new PaymentAccountSummary(1L, "Checking"),
                        new PaymentAccountSummary(2L, "Savings")),
                paymentAccountService.findByIsActiveTrueOrderByNameAsc());
        verify(paymentAccountRepository).findByIsActiveTrueOrderByNameAsc();
    }

    @Test
    void testExistsByNameIgnoreCase() {
        when(paymentAccountRepository.existsByNameIgnoreCase("Checking")).thenReturn(true);

        assertTrue(paymentAccountService.existsByNameIgnoreCase("Checking"));
        verify(paymentAccountRepository).existsByNameIgnoreCase("Checking");
    }

    @Test
    void testExistsByNameIgnoreCaseAndIdNot() {
        when(paymentAccountRepository.existsByNameIgnoreCaseAndIdNot("Checking", 1L))
                .thenReturn(false);

        assertFalse(paymentAccountService.existsByNameIgnoreCaseAndIdNot("Checking", 1L));
        verify(paymentAccountRepository).existsByNameIgnoreCaseAndIdNot("Checking", 1L);
    }
}
