package com.property.budget.tracker.expenses.api;

import java.util.Optional;

public interface PaymentAccountLookup {

    Optional<PaymentAccountSummary> getPaymentAccountSummaryById(Long paymentAccountId);
}
