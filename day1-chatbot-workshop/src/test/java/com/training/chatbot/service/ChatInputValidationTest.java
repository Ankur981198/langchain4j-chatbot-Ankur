package com.training.chatbot.service;

import com.training.chatbot.ai.ChatAssistant;
import com.training.chatbot.api.ChatRequest;
import com.training.chatbot.config.ChatbotProperties;
import com.training.chatbot.tools.ToolAuditLog;
import org.junit.jupiter.api.Test;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

class ChatInputValidationTest {

    private final ChatAssistant assistant = (conversationId, userMessage, parameters) -> "ok";
    private final ChatbotProperties properties = new ChatbotProperties(
            new ChatbotProperties.Gemini("test-key", "gemini-2.5-flash"),
            new ChatbotProperties.Defaults("default", 0.2, 350),
            new ChatbotProperties.Limits(2000, 32, 1200)
    );
    private final ChatApplicationService service = new ChatApplicationService(assistant, properties, new ToolAuditLog());

    @Test
    void rejectsBlankInput() {
        InvalidChatInputException error = assertThrows(
                InvalidChatInputException.class,
                () -> service.chat(new ChatRequest("demo", "   ", 0.2, 350, false))
        );
        assertEquals("Please enter a message before sending the chat request.", error.getMessage());
    }

    @Test
    void returnsFallbackForSimulatedFailure() {
        var response = service.chat(new ChatRequest("demo", "hello", 0.2, 350, true));

        assertEquals(true, response.fallback());
        assertEquals("AI_MODEL_FAILURE", response.errorCode());
    }
}
