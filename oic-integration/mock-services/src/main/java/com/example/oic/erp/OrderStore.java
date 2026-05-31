package com.example.oic.erp;

import com.example.oic.erp.model.Order;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import org.springframework.stereotype.Component;

@Component
public class OrderStore {

    private final ConcurrentHashMap<String, Order> orders = new ConcurrentHashMap<>();

    public void save(Order order) {
        orders.put(order.orderId(), order);
    }

    public Optional<Order> findById(String orderId) {
        return Optional.ofNullable(orders.get(orderId));
    }

    public List<Order> findByStatus(String status) {
        return orders.values().stream()
                .filter(o -> status == null || status.equalsIgnoreCase(o.status()))
                .toList();
    }

    public void updateStatus(String orderId, String status) {
        orders.computeIfPresent(orderId, (id, order) ->
                new Order(
                        order.orderId(),
                        order.customerName(),
                        order.customerEmail(),
                        order.amount(),
                        order.currency(),
                        status,
                        order.createdAt(),
                        order.lineItems()));
    }
}
