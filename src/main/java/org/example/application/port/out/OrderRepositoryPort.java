package org.example.application.port.out;

import org.example.domain.model.Order;

import java.util.Optional;

public interface OrderRepositoryPort {
    Order save(Order order);
    Optional<Order> findById(String id);
}

