package com.food.payment.messaging;

import com.food.payment.dto.PaymentRequest;
import com.food.payment.service.PaymentService;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQListener {

    private final PaymentService paymentService;

    public RabbitMQListener(PaymentService paymentService) {
        this.paymentService = paymentService;
    }

    @RabbitListener(queues = "payment.queue")
    public void handlePaymentRequest(PaymentRequest request) {
        System.out.println("Payment request received for order: " + request.getOrderId());
        paymentService.processPayment(request);
    }
}