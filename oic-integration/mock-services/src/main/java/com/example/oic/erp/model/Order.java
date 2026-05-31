package com.example.oic.erp.model;

import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;

public record Order(
        String orderId,
        String customerName,
        String customerEmail,
        BigDecimal amount,
        String currency,
        String status,
        Instant createdAt,
        List<LineItem> lineItems
) {
    public record LineItem(String sku, int quantity) {}
}
