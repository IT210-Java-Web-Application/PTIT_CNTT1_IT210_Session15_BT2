package com.rk.bt2.service;

import com.rk.bt2.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class OrderService {

    private final OrderRepository orderRepository;

    public String cancelOrder(Long orderId) {
        int updatedRows = orderRepository.cancelFraudulentOrder(orderId);

        if (updatedRows == 0) {
            return "Order cannot be cancelled!";
        }

        return "Order cancelled successfully!";
    }
}