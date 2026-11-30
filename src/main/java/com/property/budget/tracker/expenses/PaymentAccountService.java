package com.property.budget.tracker.expenses;

import com.property.budget.tracker.exceptions.PaymentAccountNotFoundException;

import org.springframework.stereotype.Service;

@Service
public class PaymentAccountService {

    private final PaymentAccountRepository paymentAccountRepository;

    public PaymentAccountService(PaymentAccountRepository paymentAccountRepository) {
        this.paymentAccountRepository = paymentAccountRepository;
    }

    public PaymentAccount createPaymentAccount(Long id, String name, boolean isActive) {
        PaymentAccount paymentAccount = new PaymentAccount();
        paymentAccount.setId(id);
        paymentAccount.setName(name);
        paymentAccount.setActive(isActive);

        return paymentAccountRepository.save(paymentAccount);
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
}
