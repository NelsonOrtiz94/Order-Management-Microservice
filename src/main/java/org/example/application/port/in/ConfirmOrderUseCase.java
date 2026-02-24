package org.example.application.port.in;

import org.example.application.response.OrderResponse;

public interface ConfirmOrderUseCase {
    OrderResponse confirmOrder(String orderId);
}

