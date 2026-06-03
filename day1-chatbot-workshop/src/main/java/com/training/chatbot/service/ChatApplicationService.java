package com.training.chatbot.service;

import com.training.chatbot.ai.ChatAssistant;
import com.training.chatbot.api.ChatRequest;
import com.training.chatbot.api.ChatResponse;
import com.training.chatbot.config.ChatbotProperties;
import com.training.chatbot.tools.ToolAuditLog;
import dev.langchain4j.exception.RateLimitException;
import dev.langchain4j.model.chat.request.ChatRequestParameters;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class ChatApplicationService {

    private static final String FALLBACK_MESSAGE = "I am sorry, the AI model is temporarily unavailable. Please try again in a moment.";

    private final ChatAssistant assistant;
    private final ChatbotProperties properties;
    private final ToolAuditLog toolAuditLog;

    public ChatApplicationService(ChatAssistant assistant, ChatbotProperties properties, ToolAuditLog toolAuditLog) {
        this.assistant = assistant;
        this.properties = properties;
        this.toolAuditLog = toolAuditLog;
    }

    public ChatResponse chat(ChatRequest request) {
        if (request == null) {
            throw new InvalidChatInputException("Please send a JSON request body with a message.");
        }

        String message = validateMessage(request.message());
        String conversationId = valueOrDefault(request.conversationId(), properties.defaults().conversationId());
        double temperature = validateTemperature(request.temperature() == null ? properties.defaults().temperature() : request.temperature());
        int maxTokens = validateMaxTokens(request.maxTokens() == null ? properties.defaults().maxTokens() : request.maxTokens());

        toolAuditLog.clear();
        try {
            if (request.simulateFailure()) {
                throw new IllegalStateException("Simulated model failure requested by client");
            }

            ChatRequestParameters parameters = ChatRequestParameters.builder()
                    .temperature(temperature)
                    .maxOutputTokens(maxTokens)
                    .build();

            String answer = assistant.chat(conversationId, message, parameters);
            return new ChatResponse(conversationId, answer, temperature, maxTokens, toolAuditLog.snapshot(), false, null);
        } catch (RateLimitException ex) {
            return new ChatResponse(conversationId,
                    "Gemini API rate limit exceeded. Please wait and try again later.",
                    temperature,
                    maxTokens,
                    toolAuditLog.snapshot(),
                    true,
                    "RATE_LIMIT_EXCEEDED");
        } catch (Exception ex) {
            String errorMessage = FALLBACK_MESSAGE;
            if (ex instanceof IllegalStateException ||
                    (ex.getMessage() != null && ex.getMessage().toLowerCase().contains("api key"))) {
                errorMessage = ex.getMessage();
            }
            return new ChatResponse(conversationId, errorMessage, temperature, maxTokens, toolAuditLog.snapshot(), true, "AI_MODEL_FAILURE");
        } finally {
            toolAuditLog.clear();
        }
    }

    public ChatResponse invalidInputResponse(ChatRequest request, String errorMessage) {
        String conversationId = request == null ? properties.defaults().conversationId() : valueOrDefault(request.conversationId(), properties.defaults().conversationId());
        double temperature = request == null || request.temperature() == null ? properties.defaults().temperature() : request.temperature();
        int maxTokens = request == null || request.maxTokens() == null ? properties.defaults().maxTokens() : request.maxTokens();
        return new ChatResponse(conversationId, errorMessage, temperature, maxTokens, List.of(), true, "INVALID_INPUT");
    }

    private String validateMessage(String message) {
        if (message == null || message.trim().isEmpty()) {
            throw new InvalidChatInputException("Please enter a message before sending the chat request.");
        }
        String trimmed = message.trim();
        if (trimmed.length() > properties.limits().maxMessageLength()) {
            throw new InvalidChatInputException("Message is too long. Maximum length is " + properties.limits().maxMessageLength() + " characters.");
        }
        return trimmed;
    }

    private double validateTemperature(double temperature) {
        if (temperature < 0.0 || temperature > 2.0) {
            throw new InvalidChatInputException("Temperature must be between 0.0 and 2.0.");
        }
        return temperature;
    }

    private int validateMaxTokens(int maxTokens) {
        if (maxTokens < properties.limits().minMaxTokens() || maxTokens > properties.limits().maxMaxTokens()) {
            throw new InvalidChatInputException("Max tokens must be between "
                    + properties.limits().minMaxTokens() + " and " + properties.limits().maxMaxTokens() + ".");
        }
        return maxTokens;
    }

    private String valueOrDefault(String value, String defaultValue) {
        return value == null || value.trim().isEmpty() ? defaultValue : value.trim();
    }
}
