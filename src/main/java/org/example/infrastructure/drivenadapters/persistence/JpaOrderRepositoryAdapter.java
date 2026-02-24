package org.example.infrastructure.drivenadapters.persistence;

import org.example.application.port.out.OrderRepositoryPort;
import org.example.domain.model.Order;
import org.example.infrastructure.drivenadapters.persistence.mapper.OrderPersistenceMapper;
import org.example.infrastructure.drivenadapters.persistence.repository.SpringOrderRepository;
import org.springframework.context.annotation.Primary;
import org.springframework.stereotype.Component;

import java.util.Optional;

/**
 * Adaptador de salida real: persiste órdenes en H2 usando JPA.
 * Implementa el puerto de salida definido en application/port/out.
 * El dominio NUNCA sabe que existe JPA.
 */
@Component
@Primary
public class JpaOrderRepositoryAdapter implements OrderRepositoryPort {

    private final SpringOrderRepository springRepository;

    public JpaOrderRepositoryAdapter(SpringOrderRepository springRepository) {
        this.springRepository = springRepository;
    }

    @Override
    public Order save(Order order) {
        var jpaEntity = OrderPersistenceMapper.toJpaEntity(order);
        springRepository.save(jpaEntity);
        return order;
    }

    @Override
    public Optional<Order> findById(String id) {
        return springRepository.findById(id)
                .map(OrderPersistenceMapper::toDomain);
    }
}

