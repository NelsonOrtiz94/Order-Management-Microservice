package org.example.application.usecase;

import org.example.application.port.in.ConfirmOrderUseCase;
import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.exception.OrderNotFoundException;
import org.example.domain.model.Order;

public class ConfirmOrderService implements ConfirmOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final DomainEventPublisher eventPublisher;

    public ConfirmOrderService(OrderRepositoryPort orderRepository, DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public OrderResponse confirmOrder(String orderId) {
        Order order = orderRepository.findById(orderId)
                .orElseThrow(() -> new OrderNotFoundException(orderId));

        order.confirm();
        Order savedOrder = orderRepository.save(order);

        eventPublisher.publish(savedOrder.pullDomainEvents());

        return OrderResponse.from(savedOrder);
    }
}
