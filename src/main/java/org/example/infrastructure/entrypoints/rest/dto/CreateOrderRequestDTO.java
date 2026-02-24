package org.example.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record CreateOrderRequestDTO(String customerId, List<ProductDTO> products) {

    public record ProductDTO(String id, String name, double price) {}
}

