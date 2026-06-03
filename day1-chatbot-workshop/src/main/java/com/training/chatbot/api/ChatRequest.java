package com.training.chatbot.api;

public record ChatRequest(
        String conversationId,
        String message,
        Double temperature,
        Integer maxTokens,
        boolean simulateFailure
) {
}
