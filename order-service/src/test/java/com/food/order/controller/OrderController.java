package com.food.order.controller;

import com.food.order.dto.OrderRequest;
import com.food.order.dto.OrderResponse;
import com.food.order.dto.PaymentResult;
import com.food.order.dto.DeliveryStatus;
import com.food.order.service.OrderService;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/orders")
public class OrderController {

    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    @PostMapping
    public OrderResponse createOrder(@RequestBody OrderRequest request) {
        return orderService.createOrder(request);
    }

    @GetMapping("/{id}")
    public OrderResponse getOrder(@PathVariable String id) {
        return orderService.getOrder(id);
    }

    @PostMapping("/webhooks/payment")
    public void handlePayment(@RequestBody PaymentResult result) {
        orderService.handlePaymentResult(result);
    }

    @PostMapping("/webhooks/delivery")
    public void handleDelivery(@RequestBody DeliveryStatus status) {
        orderService.handleDeliveryStatus(status);
    }
}