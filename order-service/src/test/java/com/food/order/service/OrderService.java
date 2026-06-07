package com.food.order.service;

import com.food.order.dto.*;
import com.food.order.entity.Order;
import com.food.order.entity.OrderItem;
import com.food.order.messaging.KafkaEventPublisher;
import com.food.order.messaging.RabbitMQSender;
import com.food.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;
import java.time.LocalDateTime;
import java.util.UUID;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;
    private final RabbitMQSender rabbitMQSender;
    private final KafkaEventPublisher kafkaEventPublisher;

    @Value("${customer.service.url}")
    private String customerServiceUrl;

    @Value("${restaurant.service.url}")
    private String restaurantServiceUrl;

    public OrderService(OrderRepository orderRepository,
                        RabbitMQSender rabbitMQSender,
                        KafkaEventPublisher kafkaEventPublisher) {
        this.orderRepository = orderRepository;
        this.restTemplate = new RestTemplate();
        this.rabbitMQSender = rabbitMQSender;
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    public OrderResponse createOrder(OrderRequest request) {
        // 1. Get Customer Info
        Customer customer = restTemplate.getForObject(
                customerServiceUrl + "/api/customers/" + request.getCustomerId(),
                Customer.class);
        if (customer == null) {
            throw new RuntimeException("Customer not found");
        }

        // 2. Get Menu Item
        MenuItemSnapshot menuItem = restTemplate.getForObject(
                restaurantServiceUrl + "/api/restaurants/" + request.getRestaurantId() +
                        "/menu/" + request.getMenuItemId(),
                MenuItemSnapshot.class);
        if (menuItem == null) {
            throw new RuntimeException("Menu item not found");
        }

        // 3. Create Order
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryAddress(customer.getDeliveryAddress());

        OrderItem item = new OrderItem();
        item.setMenuItemId(menuItem.getId());
        item.setName(menuItem.getName());
        item.setQuantity(request.getQuantity());
        item.setPrice(menuItem.getPrice());
        order.getItems().add(item);
        order.setTotalAmount(menuItem.getPrice() * request.getQuantity());

        Order savedOrder = orderRepository.save(order);

        // 4. Send Payment Request (RabbitMQ)
        PaymentRequest paymentRequest = new PaymentRequest();
        paymentRequest.setOrderId(savedOrder.getId());
        paymentRequest.setAmount(savedOrder.getTotalAmount());
        paymentRequest.setCurrency("USD");
        paymentRequest.setPaymentMethod("credit_card");
        paymentRequest.setCustomerId(savedOrder.getCustomerId());
        rabbitMQSender.sendPaymentRequest(paymentRequest);

        // 5. Publish OrderPlaced Event (Kafka)
        OrderPlacedEvent event = new OrderPlacedEvent();
        event.setEventId(UUID.randomUUID().toString());
        event.setEventType("ORDER_PLACED");
        event.setTimestamp(LocalDateTime.now().toString());
        event.setOrderId(savedOrder.getId());
        event.setCustomerId(savedOrder.getCustomerId());
        event.setRestaurantId(savedOrder.getRestaurantId());
        event.setTotalAmount(savedOrder.getTotalAmount());
        event.setStatus("PLACED");
        kafkaEventPublisher.publish("order_events", event);

        return mapToResponse(savedOrder);
    }

    public OrderResponse getOrder(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found"));
        return mapToResponse(order);
    }

    public void handlePaymentResult(PaymentResult result) {
        Order order = orderRepository.findById(result.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        if ("SUCCESS".equals(result.getStatus())) {
            order.setStatus("PAID");
            orderRepository.save(order);
        } else {
            order.setStatus("CANCELLED");
            orderRepository.save(order);
        }
    }

    public void handleDeliveryStatus(DeliveryStatus status) {
        Order order = orderRepository.findById(status.getOrderId())
                .orElseThrow(() -> new RuntimeException("Order not found"));
        order.setStatus(status.getStatus());
        orderRepository.save(order);
    }

    private OrderResponse mapToResponse(Order order) {
        OrderResponse response = new OrderResponse();
        response.setId(order.getId());
        response.setCustomerId(order.getCustomerId());
        response.setRestaurantId(order.getRestaurantId());
        response.setOrderDate(order.getOrderDate());
        response.setTotalAmount(order.getTotalAmount());
        response.setStatus(order.getStatus());
        response.setDeliveryAddress(order.getDeliveryAddress());
        response.setItems(order.getItems());
        return response;
    }
}