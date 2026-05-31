package com.example.oic.events;

import com.example.oic.erp.model.Order;
import java.time.Instant;

public record OrderEvent(
        String eventType,
        String eventId,
        Instant timestamp,
        Order payload
) {
    public static OrderEvent created(Order order, String eventId) {
        return new OrderEvent("ORDER_CREATED", eventId, Instant.now(), order);
    }
}
