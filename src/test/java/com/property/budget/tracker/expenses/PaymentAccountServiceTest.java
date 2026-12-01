package com.property.budget.tracker.expenses;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertFalse;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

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
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentAccount result = paymentAccountService.createPaymentAccount(1L, "Checking", true);

        assertEquals(1L, result.getId());
        assertEquals("Checking", result.getName());
        assertTrue(result.isActive());
        verify(paymentAccountRepository).save(result);
    }

    @Test
    void testUpdatePaymentAccount() {
        PaymentAccount paymentAccount = new PaymentAccount();
        paymentAccount.setActive(true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(paymentAccountRepository.save(paymentAccount)).thenReturn(paymentAccount);

        PaymentAccount result = paymentAccountService.updatePaymentAccount(1L, "Savings", false);

        assertSame(paymentAccount, result);
        assertEquals("Savings", result.getName());
        assertFalse(result.isActive());
        verify(paymentAccountRepository).save(paymentAccount);
    }

    @Test
    void updateMissingPaymentAccountThrows() {
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () -> paymentAccountService.updatePaymentAccount(7L, "Checking", true));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
    }

    @Test
    void testDeactivatePaymentAccount() {
        PaymentAccount paymentAccount = new PaymentAccount();
        paymentAccount.setActive(true);
        when(paymentAccountRepository.findById(1L)).thenReturn(Optional.of(paymentAccount));
        when(paymentAccountRepository.save(paymentAccount)).thenReturn(paymentAccount);

        paymentAccountService.deactivatePaymentAccount(1L);

        assertFalse(paymentAccount.isActive());
        verify(paymentAccountRepository).save(paymentAccount);
    }

    @Test
    void deactivateMissingPaymentAccountThrows() {
        when(paymentAccountRepository.findById(7L)).thenReturn(Optional.empty());

        PaymentAccountNotFoundException exception =
                assertThrows(
                        PaymentAccountNotFoundException.class,
                        () -> paymentAccountService.deactivatePaymentAccount(7L));

        assertEquals("Payment account not found with ID: 7", exception.getMessage());
    }

    @Test
    void testFindByIsActiveTrueOrderByNameAsc() {
        List<PaymentAccount> paymentAccounts = List.of(new PaymentAccount());
        when(paymentAccountRepository.findByIsActiveTrueOrderByNameAsc())
                .thenReturn(paymentAccounts);

        assertSame(paymentAccounts, paymentAccountService.findByIsActiveTrueOrderByNameAsc());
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
