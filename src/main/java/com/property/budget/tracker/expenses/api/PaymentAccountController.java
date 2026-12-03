package com.property.budget.tracker.expenses.api;

import com.property.budget.tracker.expenses.application.PaymentAccountService;

import org.springdoc.core.annotations.ParameterObject;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/api/paymentAccounts")
public class PaymentAccountController {

    private final PaymentAccountService paymentAccountService;

    public PaymentAccountController(PaymentAccountService paymentAccountService) {
        this.paymentAccountService = paymentAccountService;
    }

    @PostMapping("/createPaymentAccount")
    public ResponseEntity<PaymentAccountSummary> createPaymentAccount(
            @RequestBody PaymentAccountRequest paymentAccountRequest) {
        return ResponseEntity.ok(paymentAccountService.createPaymentAccount(paymentAccountRequest));
    }

    @PostMapping("/createPaymentAccount/form")
    public ResponseEntity<PaymentAccountSummary> createPaymentAccountFromParameters(
            @ParameterObject @ModelAttribute PaymentAccountRequest paymentAccountRequest) {
        return ResponseEntity.ok(paymentAccountService.createPaymentAccount(paymentAccountRequest));
    }

    @PostMapping("/updatePaymentAccount/{id}")
    public ResponseEntity<PaymentAccountSummary> updatePaymentAccount(
            @PathVariable Long id, @RequestBody PaymentAccountRequest paymentAccountRequest) {
        return ResponseEntity.ok(
                paymentAccountService.updatePaymentAccount(id, paymentAccountRequest));
    }

    @PostMapping("/deactivatePaymentAccount/{id}")
    public ResponseEntity<Void> deactivatePaymentAccount(@PathVariable Long id) {
        paymentAccountService.deactivatePaymentAccount(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/findByIsActiveTrueOrderByNameAsc")
    public ResponseEntity<List<PaymentAccountSummary>> findByIsActiveTrueOrderByNameAsc() {
        return ResponseEntity.ok(paymentAccountService.findByIsActiveTrueOrderByNameAsc());
    }

    @GetMapping("/existsByNameIgnoreCase")
    public ResponseEntity<Boolean> existsByNameIgnoreCase(@RequestParam String name) {
        return ResponseEntity.ok(paymentAccountService.existsByNameIgnoreCase(name));
    }

    @GetMapping("/existsByNameIgnoreCaseAndIdNot")
    public ResponseEntity<Boolean> existsByNameIgnoreCaseAndIdNot(
            @RequestParam String name, @RequestParam Long id) {
        return ResponseEntity.ok(paymentAccountService.existsByNameIgnoreCaseAndIdNot(name, id));
    }
}
