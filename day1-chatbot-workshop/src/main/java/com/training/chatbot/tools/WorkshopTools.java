package com.training.chatbot.tools;

import dev.langchain4j.agent.tool.Tool;
import org.springframework.stereotype.Component;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.Map;

@Component
public class WorkshopTools {

    private final ToolAuditLog auditLog;
    private final Map<String, ProductDetails> products = Map.of(
            "AI-101", new ProductDetails("AI-101", "Agentic AI Starter Kit", new BigDecimal("4999.00"), 14, "1 year", "Best for workshop demos"),
            "LC4J-200", new ProductDetails("LC4J-200", "LangChain4j Developer License", new BigDecimal("2999.00"), 50, "6 months", "Includes sample projects"),
            "BOT-500", new ProductDetails("BOT-500", "Enterprise Chatbot Support Pack", new BigDecimal("8999.00"), 7, "2 years", "Priority setup support")
    );

    public WorkshopTools(ToolAuditLog auditLog) {
        this.auditLog = auditLog;
    }

    @Tool("Fetch product details by SKU. Use this for price, stock, warranty, or product availability questions.")
    public ProductDetails getProductDetails(String sku) {
        String normalizedSku = sku == null ? "" : sku.trim().toUpperCase();
        ProductDetails details = products.getOrDefault(
                normalizedSku,
                new ProductDetails(normalizedSku, "Unknown product", BigDecimal.ZERO, 0, "N/A", "SKU not found")
        );
        auditLog.record("getProductDetails", normalizedSku, details);
        return details;
    }

    @Tool("Calculate an order total from unit price, quantity, discount percent, and tax percent.")
    public CalculationResult calculateOrderTotal(double unitPrice, int quantity, double discountPercent, double taxPercent) {
        BigDecimal subtotal = BigDecimal.valueOf(unitPrice)
                .multiply(BigDecimal.valueOf(quantity))
                .setScale(2, RoundingMode.HALF_UP);
        BigDecimal discount = subtotal
                .multiply(BigDecimal.valueOf(discountPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        BigDecimal taxable = subtotal.subtract(discount);
        BigDecimal tax = taxable
                .multiply(BigDecimal.valueOf(taxPercent))
                .divide(BigDecimal.valueOf(100), 2, RoundingMode.HALF_UP);
        CalculationResult result = new CalculationResult(subtotal, discount, tax, taxable.add(tax).setScale(2, RoundingMode.HALF_UP));
        auditLog.record("calculateOrderTotal", "unitPrice=%s, quantity=%s, discountPercent=%s, taxPercent=%s"
                .formatted(unitPrice, quantity, discountPercent, taxPercent), result);
        return result;
    }
}
