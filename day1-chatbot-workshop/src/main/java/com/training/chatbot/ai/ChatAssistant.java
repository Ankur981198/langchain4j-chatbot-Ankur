package com.training.chatbot.ai;

import dev.langchain4j.model.chat.request.ChatRequestParameters;
import dev.langchain4j.service.MemoryId;
import dev.langchain4j.service.SystemMessage;
import dev.langchain4j.service.UserMessage;
import dev.langchain4j.service.spring.AiService;

@AiService
public interface ChatAssistant {

    @SystemMessage("""
            You are Enterprise Workshop Bot, a practical AI assistant for a Java and agentic AI training assignment.

            Behavior rules:
            - Answer clearly and concisely.
            - Ask one short clarifying question if the user request is ambiguous.
            - Use simple examples when explaining technical topics.
            - For product price, stock, warranty, or SKU questions, use the product details tool.
            - For arithmetic, discounts, tax, totals, or quantity calculations, use the calculator tool.
            - Do not invent product prices or inventory when a tool can answer it.
            - If you do not know something, say so and suggest the next best action.
            """)
    String chat(
            @MemoryId String conversationId,
            @UserMessage String userMessage,
            ChatRequestParameters parameters
    );
}
