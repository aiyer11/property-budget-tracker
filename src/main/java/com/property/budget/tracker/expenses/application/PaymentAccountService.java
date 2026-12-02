package com.property.budget.tracker.expenses.application;

import com.property.budget.tracker.expenses.api.PaymentAccountRequest;
import com.property.budget.tracker.expenses.api.PaymentAccountSummary;
import com.property.budget.tracker.expenses.domain.PaymentAccount;
import com.property.budget.tracker.expenses.exception.PaymentAccountNotFoundException;
import com.property.budget.tracker.expenses.persistance.PaymentAccountRepository;

import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class PaymentAccountService {

    private final PaymentAccountRepository paymentAccountRepository;

    public PaymentAccountService(PaymentAccountRepository paymentAccountRepository) {
        this.paymentAccountRepository = paymentAccountRepository;
    }

    public PaymentAccountSummary createPaymentAccount(PaymentAccountRequest paymentAccountRequest) {
        PaymentAccount paymentAccount = new PaymentAccount();
        paymentAccount.setName(paymentAccountRequest.name());
        paymentAccount.setActive(paymentAccountRequest.isActive());
        paymentAccount = paymentAccountRepository.save(paymentAccount);
        return new PaymentAccountSummary(paymentAccount.getId(), paymentAccount.getName());
    }

    public PaymentAccountSummary updatePaymentAccount(
            Long id, PaymentAccountRequest paymentAccountRequest) {
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(id)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(id));
        paymentAccount.setName(paymentAccountRequest.name());
        paymentAccount.setActive(paymentAccountRequest.isActive());

        return new PaymentAccountSummary(paymentAccount.getId(), paymentAccount.getName());
    }

    public void deactivatePaymentAccount(Long id) {
        PaymentAccount paymentAccount =
                paymentAccountRepository
                        .findById(id)
                        .orElseThrow(() -> new PaymentAccountNotFoundException(id));
        paymentAccount.setActive(false);
        paymentAccountRepository.save(paymentAccount);
    }

    public List<PaymentAccountSummary> findByIsActiveTrueOrderByNameAsc() {
        return paymentAccountRepository.findByIsActiveTrueOrderByNameAsc().stream()
                .map(paymentAccount ->
                        new PaymentAccountSummary(paymentAccount.getId(), paymentAccount.getName()))
                .collect(Collectors.toList());
    }

    public boolean existsByNameIgnoreCase(String name) {
        return paymentAccountRepository.existsByNameIgnoreCase(name);
    }

    public boolean existsByNameIgnoreCaseAndIdNot(String name, Long id) {
        return paymentAccountRepository.existsByNameIgnoreCaseAndIdNot(name, id);
    }
}
