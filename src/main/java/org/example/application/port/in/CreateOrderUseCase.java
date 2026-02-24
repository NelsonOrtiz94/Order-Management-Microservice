package org.example.application.port.in;

import org.example.application.command.CreateOrderCommand;
import org.example.application.response.OrderResponse;

public interface CreateOrderUseCase {
    OrderResponse createOrder(CreateOrderCommand command);
}

