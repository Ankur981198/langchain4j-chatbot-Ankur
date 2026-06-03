package com.training.chatbot.config;

import dev.langchain4j.model.chat.ChatModel;
import dev.langchain4j.model.googleai.GoogleAiGeminiChatModel;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.util.StringUtils;

@Configuration
public class GeminiModelConfig {

    @Bean
    ChatModel chatModel(ChatbotProperties properties) {
        String apiKey = properties.gemini().apiKey();
        String modelName = properties.gemini().modelName();

        if (!StringUtils.hasText(apiKey) || "missing-gemini-api-key".equals(apiKey.trim())) {
            throw new IllegalStateException("Gemini API key is missing. Set GEMINI_API_KEY or chatbot.gemini.api-key before running the application.");
        }

        if (!StringUtils.hasText(modelName)) {
            throw new IllegalStateException("Gemini model name is missing. Set chatbot.gemini.model-name in application.yml or environment.");
        }

        return GoogleAiGeminiChatModel.builder()
                .apiKey(apiKey.trim())
                .modelName(modelName.trim())
                .build();
    }
}
