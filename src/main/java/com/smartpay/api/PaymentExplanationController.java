package com.smartpay.api;

import java.util.Map;

import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

@RestController
@RequestMapping("/api/payments")
public class PaymentExplanationController {

    private final PaymentService paymentService;
    private final PaymentExplanationService explanationService;

    public PaymentExplanationController(
            PaymentService paymentService,
            PaymentExplanationService explanationService) {
        this.paymentService = paymentService;
        this.explanationService = explanationService;
    }

    @GetMapping("/{id}/explanation")
    public Map<String, String> explain(@PathVariable Long id) {
        PaymentResponse payment = paymentService.getPayment(id);

        String explanation;
        try {
            explanation = explanationService.explain(payment.status());
        } catch (RuntimeException ex) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment explanation is unavailable",
                    ex);
        }

        if (explanation == null || explanation.isBlank()) {
            throw new ResponseStatusException(
                    HttpStatus.SERVICE_UNAVAILABLE,
                    "Payment explanation is unavailable");
        }

        return Map.of("explanation", explanation);
    }
}
