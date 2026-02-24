package org.example.application.usecase;

import org.example.application.port.in.CancelOrderUseCase;
import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.exception.OrderNotFoundException;
import org.example.domain.model.Order;

public class CancelOrderService implements CancelOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final DomainEventPublisher eventPublisher;

    public CancelOrderService(OrderRepositoryPort orderRepository, DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public OrderResponse cancelOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.cancel();
        Order savedOrder = orderRepository.save(order);

        eventPublisher.publish(savedOrder.pullDomainEvents());

        return OrderResponse.from(savedOrder);
    }
}
