package org.example.infrastructure.entrypoints.rest;

import org.example.application.port.in.CancelOrderUseCase;
import org.example.application.port.in.ConfirmOrderUseCase;
import org.example.application.port.in.CreateOrderUseCase;
import org.example.application.port.in.GetOrderUseCase;
import org.example.infrastructure.entrypoints.rest.dto.CreateOrderRequestDTO;
import org.example.infrastructure.entrypoints.rest.dto.OrderResponseDTO;
import org.example.infrastructure.entrypoints.rest.mapper.OrderRestMapper;
import org.springframework.http.HttpStatus;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/orders")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final ConfirmOrderUseCase confirmOrderUseCase;
    private final CancelOrderUseCase cancelOrderUseCase;
    private final GetOrderUseCase getOrderUseCase;

    public OrderController(
            CreateOrderUseCase createOrderUseCase,
            ConfirmOrderUseCase confirmOrderUseCase,
            CancelOrderUseCase cancelOrderUseCase,
            GetOrderUseCase getOrderUseCase
    ) {
        this.createOrderUseCase = createOrderUseCase;
        this.confirmOrderUseCase = confirmOrderUseCase;
        this.cancelOrderUseCase = cancelOrderUseCase;
        this.getOrderUseCase = getOrderUseCase;
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public OrderResponseDTO createOrder(@RequestBody CreateOrderRequestDTO requestDTO) {
        return OrderRestMapper.toDTO(
                createOrderUseCase.createOrder(OrderRestMapper.toCommand(requestDTO))
        );
    }

    @PutMapping("/{id}/confirm")
    public OrderResponseDTO confirmOrder(@PathVariable String id) {
        return OrderRestMapper.toDTO(confirmOrderUseCase.confirmOrder(id));
    }

    @PutMapping("/{id}/cancel")
    public OrderResponseDTO cancelOrder(@PathVariable String id) {
        return OrderRestMapper.toDTO(cancelOrderUseCase.cancelOrder(id));
    }

    @GetMapping("/{id}")
    public OrderResponseDTO getOrder(@PathVariable String id) {
        return OrderRestMapper.toDTO(getOrderUseCase.getOrderById(id));
    }
}

