package org.example.application.usecase;

import org.example.application.command.CreateOrderCommand;
import org.example.application.port.in.CreateOrderUseCase;
import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.response.OrderResponse;
import org.example.domain.model.Order;
import org.example.domain.model.Product;
import org.example.domain.valueobject.CustomerId;
import org.example.domain.valueobject.Money;

import java.util.List;

public class CreateOrderService implements CreateOrderUseCase {

    private final OrderRepositoryPort orderRepository;
    private final DomainEventPublisher eventPublisher;

    public CreateOrderService(OrderRepositoryPort orderRepository, DomainEventPublisher eventPublisher) {
        this.orderRepository = orderRepository;
        this.eventPublisher = eventPublisher;
    }

    @Override
    public OrderResponse createOrder(CreateOrderCommand command) {
        List<Product> products = command.products().stream()
                .map(p -> new Product(p.id(), p.name(), Money.of(p.price())))
                .toList();

        Order order = new Order(CustomerId.of(command.customerId()), products);
        Order savedOrder = orderRepository.save(order);

        // Publicar eventos DESPUÉS de persistir
        eventPublisher.publish(savedOrder.pullDomainEvents());

        return OrderResponse.from(savedOrder);
    }
}
