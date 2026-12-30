package com.smartpay.api;

import java.math.BigDecimal;

import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.stereotype.Service;

@Service
public class PaymentService {

    private final PaymentRepository repository;

    public PaymentService(PaymentRepository repository) {
        this.repository = repository;
    }

    public PaymentResponse createPayment(PaymentRequest request) {
        if (repository.findByIdempotencyKey(request.idempotencyKey()).isPresent()) {
            throw new DuplicatePaymentException();
        }

        Payment payment = new Payment(
                request.idempotencyKey(),
                request.amount(),
                request.currency()
        );

        if (request.amount().compareTo(new BigDecimal("13.00")) == 0) {
            payment.setStatus(PaymentStatus.FAILED);
        } else {
            payment.setStatus(PaymentStatus.SUCCESS);
        }

        try {
            Payment saved = repository.saveAndFlush(payment);
            return toResponse(saved);
        } catch (DataIntegrityViolationException exception) {
            if (repository.findByIdempotencyKey(request.idempotencyKey()).isPresent()) {
                throw new DuplicatePaymentException();
            }
            throw exception;
        }
    }
    public PaymentResponse getPayment(Long id) {
        Payment payment = repository.findById(id)
                .orElseThrow(() -> new PaymentNotFoundException(id));

        return toResponse(payment);
    }

    private PaymentResponse toResponse(Payment payment) {
        return new PaymentResponse(
                payment.getId(),
                payment.getIdempotencyKey(),
                payment.getAmount(),
                payment.getCurrency(),
                payment.getStatus()
        );
    }
    public java.util.List<PaymentResponse> getRecentPayments() {
        return repository.findAll(
                org.springframework.data.domain.PageRequest.of(
                        0, 50,
                        org.springframework.data.domain.Sort.by("id").descending()
                )
        ).map(this::toResponse).getContent();
    }
}
