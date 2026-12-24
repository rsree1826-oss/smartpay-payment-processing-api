package com.smartpay.api;

import java.math.BigDecimal;
import java.util.Optional;

import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.never;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class PaymentServiceTest {

    @Test
    void createsSuccessfulPayment() {
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repository);

        PaymentRequest request = new PaymentRequest(
                "test-001",
                new BigDecimal("25.00"),
                "USD"
        );

        when(repository.findByIdempotencyKey("test-001"))
                .thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = service.createPayment(request);

        assertEquals(PaymentStatus.SUCCESS, response.status());
        verify(repository).saveAndFlush(any(Payment.class));
    }
    @Test
    void rejectsDuplicatePayment() {
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repository);

        PaymentRequest request = new PaymentRequest(
                "test-duplicate",
                new BigDecimal("25.00"),
                "USD"
        );
        Payment existing = new Payment(
                "test-duplicate",
                new BigDecimal("25.00"),
                "USD"
        );

        when(repository.findByIdempotencyKey("test-duplicate"))
                .thenReturn(Optional.of(existing));

        assertThrows(DuplicatePaymentException.class,
                () -> service.createPayment(request));

        verify(repository, never()).saveAndFlush(any(Payment.class));
    }
    @Test
    void marksThirteenDollarPaymentAsFailed() {
        PaymentRepository repository = mock(PaymentRepository.class);
        PaymentService service = new PaymentService(repository);

        PaymentRequest request = new PaymentRequest(
                "test-failure",
                new BigDecimal("13.00"),
                "USD"
        );

        when(repository.findByIdempotencyKey("test-failure"))
                .thenReturn(Optional.empty());
        when(repository.saveAndFlush(any(Payment.class)))
                .thenAnswer(invocation -> invocation.getArgument(0));

        PaymentResponse response = service.createPayment(request);

        assertEquals(PaymentStatus.FAILED, response.status());
        verify(repository).saveAndFlush(any(Payment.class));
    }

}
