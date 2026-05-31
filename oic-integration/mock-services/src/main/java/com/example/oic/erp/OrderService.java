package com.example.oic.erp;

import com.example.oic.erp.model.CreateOrderRequest;
import com.example.oic.erp.model.Order;
import com.example.oic.events.OicWebhookClient;
import com.example.oic.events.OrderEvent;
import java.time.Instant;
import java.util.List;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class OrderService {

    private final OrderStore orderStore;
    private final OicWebhookClient webhookClient;

    public OrderService(OrderStore orderStore, OicWebhookClient webhookClient) {
        this.orderStore = orderStore;
        this.webhookClient = webhookClient;
    }

    public Order create(CreateOrderRequest request) {
        String orderId = "ORD-" + UUID.randomUUID().toString().substring(0, 8).toUpperCase();
        Order order = new Order(
                orderId,
                request.customerName(),
                request.customerEmail(),
                request.amount(),
                request.currency(),
                "NEW",
                Instant.now(),
                request.lineItems() != null ? request.lineItems() : List.of());

        orderStore.save(order);

        String eventId = UUID.randomUUID().toString();
        webhookClient.publishOrderEvent(OrderEvent.created(order, eventId));

        return order;
    }

    public List<Order> list(String status) {
        return orderStore.findByStatus(status);
    }

    public Order get(String orderId) {
        return orderStore.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));
    }

    public void markSynced(String orderId) {
        orderStore.updateStatus(orderId, "SYNCED");
    }
}
