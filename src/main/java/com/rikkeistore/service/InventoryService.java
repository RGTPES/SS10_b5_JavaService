package com.rikkeistore.service;

import com.rikkeistore.model.entity.Order;
import lombok.extern.slf4j.Slf4j;
import org.springframework.stereotype.Service;

@Service
@Slf4j
public class InventoryService {
    public void reduceStock(Order order) {
        log.info("InventoryService started stock deduction for orderCode {}", order.getOrderCode());
        throw new RuntimeException("Inventory Update Failed");
    }
}
