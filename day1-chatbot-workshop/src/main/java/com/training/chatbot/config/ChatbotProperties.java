package com.training.chatbot.config;

import org.springframework.boot.context.properties.ConfigurationProperties;

@ConfigurationProperties(prefix = "chatbot")
public record ChatbotProperties(Gemini gemini, Defaults defaults, Limits limits) {

    public record Gemini(String apiKey, String modelName) {
    }

    public record Defaults(String conversationId, double temperature, int maxTokens) {
    }

    public record Limits(int maxMessageLength, int minMaxTokens, int maxMaxTokens) {
    }
}
