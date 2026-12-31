package com.smartpay.api;

import org.springframework.ai.chat.client.ChatClient;
import org.springframework.stereotype.Service;

@Service
public class PaymentExplanationService {

    private final ChatClient chatClient;

    public PaymentExplanationService(ChatClient.Builder builder) {
        this.chatClient = builder.build();
    }

    public String explain(PaymentStatus status) {
        return chatClient.prompt()
                .user("""
                        Explain this simulated payment status in one short,
                        plain-language sentence: %s.

                        Do not invent a reason for the outcome. Do not suggest
                        that a real payment was processed.
                        """.formatted(status))
                .call()
                .content();
    }
}
