package com.food.delivery.service;

import com.food.delivery.dto.DeliveryStatus;
import com.food.delivery.dto.OrderPlacedEvent;
import com.food.delivery.entity.Delivery;
import com.food.delivery.messaging.KafkaEventPublisher;
import com.food.delivery.repository.DeliveryRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

@Service
public class DeliveryService {

    private final DeliveryRepository deliveryRepository;
    private final RestTemplate restTemplate;
    private final KafkaEventPublisher kafkaEventPublisher;

    @Value("${order.service.url}")
    private String orderServiceUrl;

    public DeliveryService(DeliveryRepository deliveryRepository,
                           KafkaEventPublisher kafkaEventPublisher) {
        this.deliveryRepository = deliveryRepository;
        this.restTemplate = new RestTemplate();
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    public void createDelivery(OrderPlacedEvent event) {
        Delivery delivery = new Delivery();
        delivery.setOrderId(event.getOrderId());
        delivery.setDeliveryAddress("Customer Address"); // In real scenario, fetch from Customer Service
        delivery.setDriverId("DRIVER-" + System.currentTimeMillis());
        delivery.setStatus("ASSIGNED");

        Delivery saved = deliveryRepository.save(delivery);

        DeliveryStatus status = new DeliveryStatus();
        status.setDeliveryId(saved.getId());
        status.setOrderId(event.getOrderId());
        status.setStatus("ASSIGNED");
        status.setEstimatedTime(saved.getExpectedTime().toString());

        // Notify Order Service
        restTemplate.postForObject(orderServiceUrl + "/api/orders/webhooks/delivery", status, Void.class);

        // Publish event
        kafkaEventPublisher.publish("delivery_events", status);

        System.out.println("Delivery created for order: " + event.getOrderId());
    }
}