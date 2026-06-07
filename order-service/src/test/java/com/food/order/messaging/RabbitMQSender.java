package com.food.order.messaging;

import com.food.order.dto.PaymentRequest;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import java.util.UUID;

@Component
public class RabbitMQSender {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQSender(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    public void sendPaymentRequest(PaymentRequest request) {
        request.setRequestId(UUID.randomUUID().toString());
        rabbitTemplate.convertAndSend("payment.exchange", "payment.request", request);
        System.out.println("Payment request sent for order: " + request.getOrderId());
    }
}