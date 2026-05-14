package com.rk.bt2.seed;

import com.rk.bt2.entity.Order;
import com.rk.bt2.repository.OrderRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;

@Component
@RequiredArgsConstructor
public class DataSeeder implements CommandLineRunner {

    private final OrderRepository orderRepository;

    @Override
    public void run(String... args) {
        orderRepository.save(Order.builder().customerName("Nguyen Van A").status("PROCESSING").build());

        orderRepository.save(Order.builder().customerName("Tran Thi B").status("DELIVERED").build());
    }
}