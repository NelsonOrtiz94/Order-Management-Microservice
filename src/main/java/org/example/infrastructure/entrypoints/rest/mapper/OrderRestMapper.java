package org.example.infrastructure.entrypoints.rest.mapper;

import org.example.application.command.CreateOrderCommand;
import org.example.application.response.OrderResponse;
import org.example.infrastructure.entrypoints.rest.dto.CreateOrderRequestDTO;
import org.example.infrastructure.entrypoints.rest.dto.OrderResponseDTO;

import java.util.List;

public class OrderRestMapper {

    private OrderRestMapper() {}

    public static CreateOrderCommand toCommand(CreateOrderRequestDTO dto) {
        List<CreateOrderCommand.ProductRequest> products = dto.products().stream()
                .map(p -> new CreateOrderCommand.ProductRequest(p.id(), p.name(), p.price()))
                .toList();

        return new CreateOrderCommand(dto.customerId(), products);
    }

    public static OrderResponseDTO toDTO(OrderResponse response) {
        List<OrderResponseDTO.ProductDetailDTO> products = response.products().stream()
                .map(p -> new OrderResponseDTO.ProductDetailDTO(p.id(), p.name(), p.price()))
                .toList();

        return new OrderResponseDTO(
                response.id(),
                response.customerId(),
                products,
                response.totalAmount(),
                response.status().name()   // ← convierte enum a String aquí, en el mapper
        );
    }
}
