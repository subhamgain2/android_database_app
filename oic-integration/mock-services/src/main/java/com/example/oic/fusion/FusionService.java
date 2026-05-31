package com.example.oic.fusion;

import com.example.oic.fusion.model.FusionAccount;
import com.example.oic.fusion.model.FusionAccountUpsert;
import com.example.oic.fusion.model.FusionSalesOrder;
import com.example.oic.fusion.model.FusionSalesOrderCreate;
import java.math.BigDecimal;
import java.time.Instant;
import java.util.List;
import java.util.Map;
import java.util.UUID;
import org.springframework.stereotype.Service;

@Service
public class FusionService {

    private final FusionOrderStore orderStore;
    private final FusionAccountStore accountStore;

    public FusionService(FusionOrderStore orderStore, FusionAccountStore accountStore) {
        this.orderStore = orderStore;
        this.accountStore = accountStore;
    }

    public FusionSalesOrder createOrder(FusionSalesOrderCreate request) {
        long headerId = orderStore.nextHeaderId();
        String orderNumber = "SO-" + headerId;
        BigDecimal amount = request.orderedAmount() != null ? request.orderedAmount() : BigDecimal.ZERO;
        FusionSalesOrder order = new FusionSalesOrder(
                headerId,
                orderNumber,
                "BOOKED",
                request.buyingPartyName(),
                request.buyingPartyEmail() != null ? request.buyingPartyEmail() : "noreply@" + headerId + ".example.com",
                request.transactionalCurrencyCode(),
                amount,
                request.customerPoNumber(),
                Instant.now());
        orderStore.save(order);
        return order;
    }

    public Map<String, Object> listOrders(String q, int limit, int offset) {
        List<FusionSalesOrder> all = orderStore.findByQuery(q);
        int end = Math.min(offset + limit, all.size());
        List<FusionSalesOrder> page = offset >= all.size() ? List.of() : all.subList(offset, end);
        return Map.of(
                "items", page,
                "count", page.size(),
                "hasMore", end < all.size(),
                "limit", limit,
                "offset", offset);
    }

    public FusionSalesOrder getOrder(long headerId) {
        return orderStore.findByHeaderId(headerId)
                .orElseThrow(() -> new FusionNotFoundException("Sales order HeaderId=" + headerId));
    }

    public FusionSalesOrder updateOrderStatus(long headerId, String statusCode) {
        FusionSalesOrder existing = getOrder(headerId);
        FusionSalesOrder updated = new FusionSalesOrder(
                existing.headerId(),
                existing.orderNumber(),
                statusCode,
                existing.buyingPartyName(),
                existing.buyingPartyEmail(),
                existing.transactionalCurrencyCode(),
                existing.orderedAmount(),
                existing.customerPoNumber(),
                existing.creationDate());
        orderStore.save(updated);
        return updated;
    }

    public FusionAccount upsertAccount(FusionAccountUpsert request) {
        String segment = request.customerClassCode() != null ? request.customerClassCode() : "STANDARD";
        return accountStore.findByEmail(request.emailAddress())
                .map(existing -> accountStore.save(new FusionAccount(
                        existing.partyNumber(),
                        request.organizationName(),
                        request.emailAddress(),
                        request.sourceSystemReference(),
                        segment)))
                .orElseGet(() -> accountStore.save(new FusionAccount(
                        "P" + UUID.randomUUID().toString().substring(0, 8).toUpperCase(),
                        request.organizationName(),
                        request.emailAddress(),
                        request.sourceSystemReference(),
                        segment)));
    }

    public Map<String, Object> listAccounts() {
        return Map.of("items", accountStore.findAll(), "count", accountStore.findAll().size());
    }

    /** Seeds an order in OIC_PENDING state for scheduled sync demos */
    public FusionSalesOrder seedPendingOrder(String name, String email, BigDecimal amount) {
        long headerId = orderStore.nextHeaderId();
        FusionSalesOrder order = new FusionSalesOrder(
                headerId,
                "SO-" + headerId,
                "OIC_PENDING",
                name,
                email,
                "USD",
                amount,
                "PO-" + headerId,
                Instant.now());
        orderStore.save(order);
        return order;
    }
}
