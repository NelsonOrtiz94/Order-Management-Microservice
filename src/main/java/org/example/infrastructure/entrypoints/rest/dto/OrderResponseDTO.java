package org.example.infrastructure.entrypoints.rest.dto;

import java.util.List;

public record OrderResponseDTO(
        String id,
        String customerId,
        List<ProductDetailDTO> products,
        double totalAmount,
        String status
) {
    public record ProductDetailDTO(String id, String name, double price) {}
}
