package com.food.payment.service;

import com.food.payment.dto.PaymentRequest;
import com.food.payment.dto.PaymentResult;
import com.food.payment.entity.Payment;
import com.food.payment.messaging.KafkaEventPublisher;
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
    private final KafkaEventPublisher kafkaEventPublisher;

    @Value("${order.service.url}")
    private String orderServiceUrl;

    public PaymentService(PaymentRepository paymentRepository,
                          KafkaEventPublisher kafkaEventPublisher) {
        this.paymentRepository = paymentRepository;
        this.restTemplate = new RestTemplate();
        this.kafkaEventPublisher = kafkaEventPublisher;
    }

    public PaymentResult processPayment(PaymentRequest request) {
        // Simulate payment processing
        Payment payment = new Payment();
        payment.setOrderId(request.getOrderId());
        payment.setAmount(request.getAmount());
        payment.setCurrency(request.getCurrency());
        payment.setPaymentMethod(request.getPaymentMethod());
        payment.setStatus("SUCCESS");

        Payment saved = paymentRepository.save(payment);

        PaymentResult result = new PaymentResult();
        result.setPaymentId(saved.getId());
        result.setOrderId(request.getOrderId());
        result.setStatus("SUCCESS");
        result.setTransactionDate(saved.getTransactionDate().format(DateTimeFormatter.ISO_LOCAL_DATE_TIME));

        // Notify Order Service via webhook
        restTemplate.postForObject(orderServiceUrl + "/api/orders/webhooks/payment", result, Void.class);

        // Publish event
        kafkaEventPublisher.publish("payment_events", result);

        return result;
    }
}