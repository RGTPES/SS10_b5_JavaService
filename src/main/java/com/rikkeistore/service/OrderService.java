package com.rikkeistore.service;

import com.rikkeistore.model.dto.CheckoutRequest;
import com.rikkeistore.model.entity.Order;
import com.rikkeistore.repository.OrderRepository;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class OrderService {
    private static final String PENDING_STATUS = "PENDING";
    private static final String SUCCESS_STATUS = "SUCCESS";

    @Autowired
    private OrderRepository orderRepository;

    @Autowired
    private PaymentService paymentService;

    @Autowired
    private InventoryService inventoryService;

    public Order checkout(CheckoutRequest checkoutRequest) {
        log.info("OrderService received checkout request for orderCode {}", checkoutRequest.getOrderCode());

        Order order = new Order();
        order.setOrderCode(checkoutRequest.getOrderCode());
        order.setTotalAmount(checkoutRequest.getAmount());
        order.setStatus(PENDING_STATUS);
        order = orderRepository.save(order);
        log.info("Order {} initialized with status {}", order.getOrderCode(), order.getStatus());

        paymentService.processPayment(order);
        inventoryService.reduceStock(order);

        order.setStatus(SUCCESS_STATUS);
        order = orderRepository.save(order);
        log.info("Order {} completed with status {}", order.getOrderCode(), order.getStatus());
        return order;
    }
}
