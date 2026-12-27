package com.smartpay.api;

import java.math.BigDecimal;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.dao.DataIntegrityViolationException;
import org.springframework.transaction.annotation.Transactional;

import static org.junit.jupiter.api.Assertions.assertThrows;

@SpringBootTest
@Transactional
class PaymentRepositoryIntegrationTest {

    @Autowired
    private PaymentRepository repository;

    @Test
    void databaseRejectsDuplicateIdempotencyKey() {
        Payment first = new Payment(
                "integration-duplicate",
                new BigDecimal("25.00"),
                "USD"
        );
        first.setStatus(PaymentStatus.SUCCESS);
        repository.saveAndFlush(first);

        Payment duplicate = new Payment(
                "integration-duplicate",
                new BigDecimal("25.00"),
                "USD"
        );
        duplicate.setStatus(PaymentStatus.SUCCESS);

        assertThrows(DataIntegrityViolationException.class,
                () -> repository.saveAndFlush(duplicate));
    }
}
