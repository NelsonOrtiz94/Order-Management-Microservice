package org.example.application.port.in;

import org.example.application.response.OrderResponse;

public interface GetOrderUseCase {
    OrderResponse getOrderById(String orderId);
}

