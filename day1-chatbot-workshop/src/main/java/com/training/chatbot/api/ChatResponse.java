package com.training.chatbot.api;

import com.training.chatbot.tools.ToolCallRecord;

import java.util.List;

public record ChatResponse(
        String conversationId,
        String answer,
        double temperature,
        int maxTokens,
        List<ToolCallRecord> toolCalls,
        boolean fallback,
        String errorCode
) {
}
