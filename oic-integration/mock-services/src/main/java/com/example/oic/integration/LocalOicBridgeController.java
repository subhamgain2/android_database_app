package com.example.oic.integration;

import com.example.oic.crm.CustomerService;
import com.example.oic.crm.model.Customer;
import com.example.oic.crm.model.CustomerUpsert;
import com.example.oic.events.OrderEvent;
import com.example.oic.erp.OrderService;
import com.example.oic.erp.model.Order;
import com.example.oic.fusion.FusionService;
import com.example.oic.fusion.model.FusionAccountUpsert;
import com.example.oic.fusion.model.FusionSalesOrder;
import java.math.BigDecimal;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

/**
 * Local stand-in for OIC integrations — use for E2E tests without a cloud tenant.
 * Mirrors order-to-crm-sync and rest-customer-lookup flows.
 */
@RestController
@RequestMapping("/local-oic")
public class LocalOicBridgeController {

    private final CustomerService customerService;
    private final OrderService orderService;
    private final FusionService fusionService;

    public LocalOicBridgeController(
            CustomerService customerService, OrderService orderService, FusionService fusionService) {
        this.customerService = customerService;
        this.orderService = orderService;
        this.fusionService = fusionService;
    }

    @PostMapping("/ORDER_TO_CRM/1.0/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Map<String, Object> orderToCrm(@RequestBody OrderEvent event) {
        Order order = event.payload();
        String segment = order.amount().doubleValue() > 1000 ? "ENTERPRISE" : "STANDARD";
        Customer customer = customerService.upsert(new CustomerUpsert(
                order.customerEmail(),
                order.customerName(),
                order.orderId(),
                segment));
        orderService.markSynced(order.orderId());

        Map<String, Object> response = new LinkedHashMap<>();
        response.put("correlationId", event.eventId());
        response.put("customerId", customer.customerId());
        response.put("status", "SYNCED");
        return response;
    }

    @GetMapping("/CUSTOMER_LOOKUP/1.0/customers")
    public Customer lookup(@RequestParam String email) {
        return customerService.getByEmail(email);
    }

    @PostMapping("/fusion-order-to-crm/run")
    @SuppressWarnings("unchecked")
    public List<Map<String, String>> runFusionOrderToCrm() {
        fusionService.seedPendingOrder("Fusion Pending Co", "pending@fusion.example.com", BigDecimal.valueOf(12000));
        List<FusionSalesOrder> pending = (List<FusionSalesOrder>) fusionService
                .listOrders("StatusCode='OIC_PENDING'", 50, 0)
                .get("items");
        return pending.stream()
                .map(order -> {
                    String segment = order.orderedAmount().doubleValue() > 10000 ? "ENTERPRISE" : "STANDARD";
                    var account = fusionService.upsertAccount(new FusionAccountUpsert(
                            order.buyingPartyName(),
                            order.buyingPartyEmail(),
                            order.orderNumber(),
                            segment));
                    fusionService.updateOrderStatus(order.headerId(), "OIC_SYNCED");
                    return Map.of(
                            "orderNumber", order.orderNumber(),
                            "partyNumber", account.partyNumber(),
                            "status", "OIC_SYNCED");
                })
                .toList();
    }

    @PostMapping("/scheduled-reconcile/run")
    public List<Map<String, String>> runScheduledReconcile() {
        return orderService.list("NEW").stream()
                .map(order -> {
                    String segment = order.amount().doubleValue() > 1000 ? "ENTERPRISE" : "STANDARD";
                    Customer customer = customerService.upsert(new CustomerUpsert(
                            order.customerEmail(),
                            order.customerName(),
                            order.orderId(),
                            segment));
                    orderService.markSynced(order.orderId());
                    return Map.of(
                            "orderId", order.orderId(),
                            "customerId", customer.customerId(),
                            "status", "SYNCED");
                })
                .toList();
    }
}
