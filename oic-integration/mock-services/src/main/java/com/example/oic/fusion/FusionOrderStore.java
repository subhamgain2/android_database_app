package com.example.oic.fusion;

import com.example.oic.fusion.model.FusionSalesOrder;
import java.util.List;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;
import java.util.concurrent.atomic.AtomicLong;
import org.springframework.stereotype.Component;

@Component
public class FusionOrderStore {

    private final ConcurrentHashMap<Long, FusionSalesOrder> orders = new ConcurrentHashMap<>();
    private final AtomicLong idSequence = new AtomicLong(10_000_000L);

    public long nextHeaderId() {
        return idSequence.incrementAndGet();
    }

    public void save(FusionSalesOrder order) {
        orders.put(order.headerId(), order);
    }

    public Optional<FusionSalesOrder> findByHeaderId(long headerId) {
        return Optional.ofNullable(orders.get(headerId));
    }

    public List<FusionSalesOrder> findByQuery(String q) {
        return orders.values().stream()
                .filter(o -> matchesQuery(o, q))
                .toList();
    }

    private boolean matchesQuery(FusionSalesOrder order, String q) {
        if (q == null || q.isBlank()) {
            return true;
        }
        if (q.contains("StatusCode='BOOKED'") && !"BOOKED".equals(order.statusCode())) {
            return false;
        }
        if (q.contains("StatusCode='OIC_PENDING'") && !"OIC_PENDING".equals(order.statusCode())) {
            return false;
        }
        if (q.contains("OIC_PENDING") && !"OIC_PENDING".equals(order.statusCode())) {
            return false;
        }
        return true;
    }
}
