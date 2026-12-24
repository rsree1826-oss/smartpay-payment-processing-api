package com.smartpay.api;

import java.math.BigDecimal;

public record PaymentResponse(
        Long id,
        String idempotencyKey,
        BigDecimal amount,
        String currency,
        PaymentStatus status
) {
}
