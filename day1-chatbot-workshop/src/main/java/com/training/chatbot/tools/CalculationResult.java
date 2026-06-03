package com.training.chatbot.tools;

import java.math.BigDecimal;

public record CalculationResult(
        BigDecimal subtotal,
        BigDecimal discount,
        BigDecimal tax,
        BigDecimal total
) {
}
