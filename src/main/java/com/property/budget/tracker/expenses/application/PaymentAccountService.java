package com.property.budget.tracker.expenses.application;

import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class PaymentAccountService {

    private final PaymentAccountRepository paymentAccountRepository;

    public PaymentAccountService(PaymentAccountRepository paymentAccountRepository) {
        this.paymentAccountRepository = paymentAccountRepository;
    }

    public PaymentAccount createPaymentAccount(Long id, String name, boolean isActive) {
        return paymentAccountRepository.save(new PaymentAccount(id, name, isActive));
    }

    public PaymentAccount updatePaymentAccount(Long id, String name, boolean isActive) {
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(id)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(id));
        paymentAccount.setName(name);
        paymentAccount.setActive(isActive);

        return paymentAccountRepository.save(paymentAccount);
    }

    public void deactivatePaymentAccount(Long id) {
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(id)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(id));
        paymentAccount.setActive(false);
        paymentAccountRepository.save(paymentAccount);
    }

    public List<PaymentAccount> findByIsActiveTrueOrderByNameAsc() {
        return paymentAccountRepository.findByIsActiveTrueOrderByNameAsc();
    }

    public boolean existsByNameIgnoreCase(String name) {
        return paymentAccountRepository.existsByNameIgnoreCase(name);
    }

    public boolean existsByNameIgnoreCaseAndIdNot(String name, Long id) {
        return paymentAccountRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }
}
