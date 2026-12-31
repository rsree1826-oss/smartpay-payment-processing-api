package com.smartpay.api;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoMoreInteractions;
import static org.mockito.Mockito.when;

import org.junit.jupiter.api.Test;
import org.springframework.http.HttpStatus;
import org.springframework.web.server.ResponseStatusException;

class PaymentExplanationControllerTest {

    private final PaymentService payments = mock(PaymentService.class);
    private final PaymentExplanationService explanations =
            mock(PaymentExplanationService.class);

    private final PaymentExplanationController controller =
            new PaymentExplanationController(payments, explanations);

    @Test
    void explainsOnlyThePaymentStatus() {
        PaymentResponse payment = mock(PaymentResponse.class);
        when(payment.status()).thenReturn(PaymentStatus.SUCCESS);
        when(payments.getPayment(1L)).thenReturn(payment);
        when(explanations.explain(PaymentStatus.SUCCESS))
                .thenReturn("The simulated payment succeeded.");

        var result = controller.explain(1L);

        assertEquals("The simulated payment succeeded.", result.get("explanation"));
        verify(payments).getPayment(1L);
        verify(explanations).explain(PaymentStatus.SUCCESS);
        verifyNoMoreInteractions(payments, explanations);
    }

    @Test
    void reportsUnavailableWhenAiFails() {
        PaymentResponse payment = mock(PaymentResponse.class);
        when(payment.status()).thenReturn(PaymentStatus.FAILED);
        when(payments.getPayment(1L)).thenReturn(payment);
        when(explanations.explain(PaymentStatus.FAILED))
                .thenThrow(new RuntimeException("Ollama unavailable"));

        var error = assertThrows(
                ResponseStatusException.class,
                () -> controller.explain(1L));

        assertEquals(HttpStatus.SERVICE_UNAVAILABLE, error.getStatusCode());
        verify(payments).getPayment(1L);
        verify(explanations).explain(PaymentStatus.FAILED);
        verifyNoMoreInteractions(payments, explanations);
    }
}
