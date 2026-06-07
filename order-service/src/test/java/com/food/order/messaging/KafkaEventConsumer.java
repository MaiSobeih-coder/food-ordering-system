package com.food.order.messaging;

import com.food.order.dto.DeliveryStatus;
import com.food.order.dto.PaymentResult;
import com.food.order.service.OrderService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaEventConsumer {

    private final OrderService orderService;

    public KafkaEventConsumer(OrderService orderService) {
        this.orderService = orderService;
    }

    @KafkaListener(topics = "payment_events", groupId = "order-group")
    public void consumePaymentResult(PaymentResult result) {
        System.out.println("Payment result received for order: " + result.getOrderId());
        orderService.handlePaymentResult(result);
    }

    @KafkaListener(topics = "delivery_events", groupId = "order-group")
    public void consumeDeliveryStatus(DeliveryStatus status) {
        System.out.println("Delivery status received for order: " + status.getOrderId());
        orderService.handleDeliveryStatus(status);
    }
}