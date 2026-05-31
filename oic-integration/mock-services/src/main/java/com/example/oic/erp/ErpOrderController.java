package com.example.oic.erp;

import com.example.oic.erp.model.CreateOrderRequest;
import com.example.oic.erp.model.Order;
import jakarta.validation.Valid;
import java.util.List;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/erp")
public class ErpOrderController {

    private final OrderService orderService;

    public ErpOrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping("/orders")
    @ResponseStatus(HttpStatus.CREATED)
    public Order create(@Valid @RequestBody CreateOrderRequest request) {
        return orderService.create(request);
    }

    @GetMapping("/orders")
    public List<Order> list(@RequestParam(required = false) String status) {
        return orderService.list(status);
    }

    @GetMapping("/orders/{orderId}")
    public Order get(@PathVariable String orderId) {
        return orderService.get(orderId);
    }

    @PostMapping("/orders/{orderId}/synced")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void markSynced(@PathVariable String orderId) {
        orderService.markSynced(orderId);
    }
}
