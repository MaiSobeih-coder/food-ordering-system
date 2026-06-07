package com.food.delivery.messaging;

import com.food.delivery.dto.OrderPlacedEvent;
import com.food.delivery.service.DeliveryService;
import org.springframework.kafka.annotation.KafkaListener;
import org.springframework.stereotype.Component;

@Component
public class KafkaEventConsumer {

    private final DeliveryService deliveryService;

    public KafkaEventConsumer(DeliveryService deliveryService) {
        this.deliveryService = deliveryService;
    }

    @KafkaListener(topics = "order_events", groupId = "delivery-group")
    public void consumeOrderPlaced(OrderPlacedEvent event) {
        if ("ORDER_PLACED".equals(event.getEventType())) {
            System.out.println("OrderPlaced event received for order: " + event.getOrderId());
            deliveryService.createDelivery(event);
        }
    }
}