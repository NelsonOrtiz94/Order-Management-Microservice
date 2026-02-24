package org.example.application.command;

import java.util.List;

public record CreateOrderCommand(String customerId, List<ProductRequest> products) {

    public record ProductRequest(String id, String name, double price) {}
}

