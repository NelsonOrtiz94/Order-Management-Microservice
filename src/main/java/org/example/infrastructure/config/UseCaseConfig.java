package org.example.infrastructure.config;

import org.example.application.port.in.CancelOrderUseCase;
import org.example.application.port.in.ConfirmOrderUseCase;
import org.example.application.port.in.CreateOrderUseCase;
import org.example.application.port.in.GetOrderUseCase;
import org.example.application.port.out.DomainEventPublisher;
import org.example.application.port.out.OrderRepositoryPort;
import org.example.application.usecase.CancelOrderService;
import org.example.application.usecase.ConfirmOrderService;
import org.example.application.usecase.CreateOrderService;
import org.example.application.usecase.GetOrderService;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;

@Configuration
public class UseCaseConfig {

    @Bean
    public CreateOrderUseCase createOrderUseCase(OrderRepositoryPort repo, DomainEventPublisher publisher) {
        return new CreateOrderService(repo, publisher);
    }

    @Bean
    public ConfirmOrderUseCase confirmOrderUseCase(OrderRepositoryPort repo, DomainEventPublisher publisher) {
        return new ConfirmOrderService(repo, publisher);
    }

    @Bean
    public CancelOrderUseCase cancelOrderUseCase(OrderRepositoryPort repo, DomainEventPublisher publisher) {
        return new CancelOrderService(repo, publisher);
    }

    @Bean
    public GetOrderUseCase getOrderUseCase(OrderRepositoryPort repo) {
        return new GetOrderService(repo);
    }
}
