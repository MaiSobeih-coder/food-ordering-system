package com.food.payment.service;

import com.food.payment.dto.PaymentRequest;
import com.food.payment.dto.PaymentResult;
import com.food.payment.entity.Payment;
import com.food.payment.repository.PaymentRepository;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestTemplate;

import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final RestTemplate restTemplate;

    @Value("${order.service.url}")
    private String orderServiceUrl;

    public PaymentService(PaymentRepository paymentRepository) {
        this.paymentRepository = paymentRepository;
        this.restTemplate = new RestTemplate();
    }

    public PaymentResult processPayment(PaymentRequest request) {
        // Create payment record
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("SUCCESS");

        Payment saved = paymentRepository.save(payment);

        // Create result
        PaymentResult result = new PaymentResult();
        result.setPaymentId(saved.getId());
        result.setOrderId(request.getOrderId());
        result.setStatus("SUCCESS");
        result.setTransactionDate(saved.getTransactionDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Notify Order Service
        try {
            restTemplate.postForObject(orderServiceUrl + "/api/orders/webhooks/payment", result, Void.class);
            System.out.println("Payment result sent to Order Service for order: " + request.getOrderId());
        } catch (Exception e) {
            System.out.println("Failed to notify Order Service: " + e.getMessage());
        }

        return result;
    }
}