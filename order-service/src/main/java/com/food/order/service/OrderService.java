package com.food.order.service;

import com.food.order.dto.*;
import com.food.order.entity.Order;
import com.food.order.entity.OrderItem;
import com.food.order.repository.OrderRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.util.List;
import java.util.stream.Collectors;

@Service
public class OrderService {

    private final OrderRepository orderRepository;
    private final RestTemplate restTemplate;

    @Value("${customer.service.url}")
    private String customerServiceUrl;

    @Value("${restaurant.service.url}")
    private String restaurantServiceUrl;

    public OrderService(OrderRepository orderRepository) {
        this.orderRepository = orderRepository;
        this.restTemplate = new RestTemplate();
    }

    public OrderResponse createOrder(OrderRequest request) {
        // Get customer info from Customer Service
        Customer customer = restTemplate.getForObject(
                customerServiceUrl + "/api/customers/" + request.getCustomerId(),
                Customer.class);

        if (customer == null) {
            throw new RuntimeException("Customer not found: " + request.getCustomerId());
        }

        // Get menu item from Restaurant Service
        MenuItemSnapshot menuItem = restTemplate.getForObject(
                restaurantServiceUrl + "/api/restaurants/" + request.getRestaurantId() + "/menu/" + request.getMenuItemId(),
                MenuItemSnapshot.class);

        if (menuItem == null) {
            throw new RuntimeException("Menu item not found: " + request.getMenuItemId());
        }

        // Create Order
        Order order = new Order();
        order.setCustomerId(request.getCustomerId());
        order.setRestaurantId(request.getRestaurantId());
        order.setDeliveryAddress(customer.getDeliveryAddress());
        order.setTotalAmount(menuItem.getPrice() * request.getQuantity());

        OrderItem item = new OrderItem();
        item.setMenuItemId(menuItem.getId());
        item.setName(menuItem.getName());
        item.setQuantity(request.getQuantity());
        item.setPrice(menuItem.getPrice());
        order.getItems().add(item);

        Order savedOrder = orderRepository.save(order);

        return mapToResponse(savedOrder);
    }

    public List<OrderResponse> getAllOrders() {
        return orderRepository.findAll().stream()
                .map(this::mapToResponse)
                .collect(Collectors.toList());
    }

    public OrderResponse findById(String id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Order not found: " + id));
        return mapToResponse(order);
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