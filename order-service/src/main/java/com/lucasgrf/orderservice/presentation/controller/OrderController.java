package com.lucasgrf.orderservice.presentation.controller;

import com.lucasgrf.orderservice.application.dto.CreateOrderInputDTO;
import com.lucasgrf.orderservice.application.dto.OrderOutputDTO;
import com.lucasgrf.orderservice.application.dto.UpdateOrderStatusInputDTO;
import com.lucasgrf.orderservice.application.usecase.CreateOrderUseCase;
import com.lucasgrf.orderservice.application.usecase.FindOrderByIdUseCase;
import com.lucasgrf.orderservice.application.usecase.ListOrdersUseCase;
import com.lucasgrf.orderservice.application.usecase.UpdateOrderStatusUseCase;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/orders")
@RequiredArgsConstructor
@Tag(name = "Orders", description = "Order lifecycle management endpoints (State Pattern + RabbitMQ events)")
@SecurityRequirement(name = "Bearer Authentication")
public class OrderController {

    private final CreateOrderUseCase createOrderUseCase;
    private final FindOrderByIdUseCase findOrderByIdUseCase;
    private final ListOrdersUseCase listOrdersUseCase;
    private final UpdateOrderStatusUseCase updateOrderStatusUseCase;

    @PostMapping
    @Operation(summary = "Create a new order", description = "Creates a new order, generates Mercado Pago checkout preference, and publishes an order.created event to RabbitMQ.")
    public ResponseEntity<OrderOutputDTO> createOrder(@RequestBody CreateOrderInputDTO input) {
        OrderOutputDTO output = createOrderUseCase.execute(input);
        return ResponseEntity.status(HttpStatus.CREATED).body(output);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Get order by ID")
    public ResponseEntity<OrderOutputDTO> getOrderById(@PathVariable String id) {
        return ResponseEntity.ok(findOrderByIdUseCase.execute(id));
    }

    @GetMapping
    @Operation(summary = "List orders (paginated, optionally filtered by customerId)")
    public ResponseEntity<Page<OrderOutputDTO>> listOrders(
            @RequestParam(required = false) String customerId,
            Pageable pageable
    ) {
        return ResponseEntity.ok(listOrdersUseCase.execute(customerId, pageable));
    }

    @PatchMapping("/{id}/status")
    @org.springframework.security.access.prepost.PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Transition order status (ADMIN only)", description = "Executes a State Pattern command (PAY, SHIP, DELIVER, CANCEL) on the order.")
    public ResponseEntity<OrderOutputDTO> updateStatus(
            @PathVariable String id,
            @RequestBody UpdateOrderStatusInputDTO input
    ) {
        UpdateOrderStatusInputDTO unifiedInput = new UpdateOrderStatusInputDTO(
                id,
                input.command(),
                input.trackingCode(),
                input.reason()
        );
        return ResponseEntity.ok(updateOrderStatusUseCase.execute(unifiedInput));
    }
}
