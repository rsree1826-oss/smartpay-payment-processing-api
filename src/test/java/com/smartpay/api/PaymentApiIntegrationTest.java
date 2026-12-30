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
    @Test
    void handlesConcurrentDuplicateRequests() throws Exception {
        String key = "concurrent-test-" + UUID.randomUUID();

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
        var ready = new java.util.concurrent.CountDownLatch(2);
        var start = new java.util.concurrent.CountDownLatch(1);

        java.util.concurrent.Callable<Integer> sendPayment = () -> {
            ready.countDown();
            if (!start.await(5, java.util.concurrent.TimeUnit.SECONDS)) {
                throw new IllegalStateException("Requests did not start in time");
            }
            return client.send(request, HttpResponse.BodyHandlers.discarding())
                    .statusCode();
        };

        try (var executor = java.util.concurrent.Executors.newFixedThreadPool(2)) {
            var first = executor.submit(sendPayment);
            var second = executor.submit(sendPayment);

            assertTrue(ready.await(5, java.util.concurrent.TimeUnit.SECONDS));
            start.countDown();

            var statuses = java.util.stream.Stream.of(
                    first.get(15, java.util.concurrent.TimeUnit.SECONDS),
                    second.get(15, java.util.concurrent.TimeUnit.SECONDS)
            ).sorted().toList();

            assertEquals(java.util.List.of(201, 409), statuses);
        } finally {
            repository.findByIdempotencyKey(key).ifPresent(repository::delete);
        }
    }
    @Test
    void rejectsNegativeAmount() throws Exception {
        String key = "invalid-amount-" + UUID.randomUUID();

        String body = """
            {
              "idempotencyKey": "%s",
              "amount": -1.00,
              "currency": "USD"
            }
            """.formatted(key);

        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/api/payments"))
                .timeout(Duration.ofSeconds(10))
                .header("Content-Type", "application/json")
                .POST(HttpRequest.BodyPublishers.ofString(body))
                .build();

        try {
            HttpResponse<String> response = HttpClient.newHttpClient().send(
                    request, HttpResponse.BodyHandlers.ofString()
            );

            assertEquals(400, response.statusCode());
            assertTrue(repository.findByIdempotencyKey(key).isEmpty());
        } finally {
            repository.findByIdempotencyKey(key).ifPresent(repository::delete);
        }
    }
    @Test
    void returnsRecentPayments() throws Exception {
        HttpRequest request = HttpRequest.newBuilder()
                .uri(URI.create("http://127.0.0.1:" + port + "/api/payments"))
                .GET()
                .build();

        HttpResponse<String> response = HttpClient.newHttpClient().send(
                request,
                HttpResponse.BodyHandlers.ofString()
        );

        assertEquals(200, response.statusCode());
        assertTrue(response.body().startsWith("["));
    }
}
