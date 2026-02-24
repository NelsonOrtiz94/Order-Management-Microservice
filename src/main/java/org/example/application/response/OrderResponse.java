package org.example.application.response;

import org.example.domain.model.Order;
import org.example.domain.model.OrderStatus;

import java.util.List;

public record OrderResponse(
        String id,
        String customerId,
        List<ProductDetail> products,
        double totalAmount,
        OrderStatus status
) {
    public record ProductDetail(String id, String name, double price) {}

    public static OrderResponse from(Order order) {
        List<ProductDetail> productDetails = order.getProducts().stream()
                .map(p -> new ProductDetail(p.getId(), p.getName(), p.getPrice().getValue()))
                .toList();

        return new OrderResponse(
                order.getId().getValue(),
                order.getCustomerId().getValue(),
                productDetails,
                order.getTotalAmount().getValue(),
                order.getStatus()
        );
    }
}

