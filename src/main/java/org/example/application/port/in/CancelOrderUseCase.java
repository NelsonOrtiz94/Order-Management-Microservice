package org.example.application.port.in;

import org.example.application.response.OrderResponse;

public interface CancelOrderUseCase {
    OrderResponse cancelOrder(String orderId);
}

