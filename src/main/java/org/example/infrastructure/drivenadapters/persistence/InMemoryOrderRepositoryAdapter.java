package org.example.infrastructure.drivenadapters.persistence;

import org.example.application.port.out.OrderRepositoryPort;
import org.example.domain.model.Order;

import java.util.Map;
import java.util.Optional;
import java.util.concurrent.ConcurrentHashMap;

/**
 * Adaptador en memoria — útil para tests y demos rápidas.
 * NO tiene @Component: el adaptador JPA (@Primary) es el activo en producción.
 */
public class InMemoryOrderRepositoryAdapter implements OrderRepositoryPort {

    private final Map<String, Order> storage = new ConcurrentHashMap<>();

    @Override
    public Order save(Order order) {
        storage.put(order.getId().getValue(), order);
        return order;
    }

    @Override
    public Optional<Order> findById(String id) {
        return Optional.ofNullable(storage.get(id));
    }
}

