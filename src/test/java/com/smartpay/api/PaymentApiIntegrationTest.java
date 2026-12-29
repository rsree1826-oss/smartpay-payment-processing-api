package com.smartpay.api;

import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpResponse;
import java.time.Duration;
import java.util.UUID;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.test.web.server.LocalServerPort;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
class PaymentApiIntegrationTest {

    @LocalServerPort
    private int port;

    @Autowired
    private PaymentRepository repository;

    @Test
    void returnsConflictForDuplicatePayment() throws Exception {
        String key = "api-test-" + UUID.randomUUID();

        String body = """
                {
                  "idempotencyKey": "%s",
                  "amount": 25.00,
                  "currency": "USD"
                }
                """.formatted(key);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/api/payments"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        HttpClient client = HttpClient.newHttpClient();

        try {
            HttpResponse<String> first = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(201, first.statusCode());

            HttpResponse<String> duplicate = client.send(
                    request, HttpResponse.BodyHandlers.ofString()
            );
            assertEquals(409, duplicate.statusCode());
            assertTrue(duplicate.body().contains("\"message\""));
        } finally {
            repository.findByIdempotencyKey(key)
                    .ifPresent(repository::delete);
        }
    }
}
