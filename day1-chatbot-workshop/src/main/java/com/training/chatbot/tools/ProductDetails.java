package com.training.chatbot.tools;

import java.math.BigDecimal;

public record ProductDetails(
        String sku,
        String name,
        BigDecimal price,
        int availableUnits,
        String warranty,
        String notes
) {
}
