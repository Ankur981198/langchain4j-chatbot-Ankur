package com.training.chatbot.tools;

import org.springframework.stereotype.Component;

import java.util.ArrayList;
import java.util.List;

@Component
public class ToolAuditLog {

    private final ThreadLocal<List<ToolCallRecord>> calls = ThreadLocal.withInitial(ArrayList::new);

    public void record(String toolName, String input, Object output) {
        calls.get().add(new ToolCallRecord(toolName, input, String.valueOf(output)));
    }

    public List<ToolCallRecord> snapshot() {
        return List.copyOf(calls.get());
    }

    public void clear() {
        calls.remove();
    }
}
