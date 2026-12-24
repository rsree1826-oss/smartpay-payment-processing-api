package com.smartpay.api;

public class DuplicatePaymentException extends RuntimeException {

    public DuplicatePaymentException() {
        super("A payment with this idempotency key already exists.");
    }
}
