package com.rikkeistore.service;

import com.rikkeistore.model.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class PaymentService {
    public void processPayment(Order order) {
        log.info("PaymentService processed payment for orderCode {} with amount {}",
                order.getOrderCode(), order.getTotalAmount());
    }
}
