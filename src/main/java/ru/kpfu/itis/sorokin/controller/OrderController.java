package ru.kpfu.itis.sorokin.controller;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import ru.kpfu.itis.sorokin.dto.*;
import ru.kpfu.itis.sorokin.service.OrderService;

import java.util.UUID;

@RestController
@RequestMapping("/api")
@RequiredArgsConstructor
public class OrderController {
    private final OrderService orderService;

    @PostMapping("/orders")
    public ResponseEntity<Void> createOrder(@Valid @RequestBody OrderCreateDto orderCreateDto) {
        orderService.create(orderCreateDto);
        return ResponseEntity.status(HttpStatus.CREATED).build();
    }

    @GetMapping("/orders")
    public ResponseEntity<OrderPageResponseDto> getOrders(@ModelAttribute @Valid OrderPageRequestDto orderPageRequestDto) {
        OrderPageResponseDto orderPageResponse = orderService.getPage(orderPageRequestDto);
        return ResponseEntity.ok(orderPageResponse);
    }

    @GetMapping("/orders/{id}")
    public ResponseEntity<OrderDetailDto> getOrder(@PathVariable UUID id) {
        OrderDetailDto orderDto = orderService.get(id);
        return ResponseEntity.ok(orderDto);
    }

    @PutMapping("/orders/{id}/status")
    public ResponseEntity<Void> updateStatus(
            @PathVariable UUID id,
            @Valid @RequestBody OrderStatusUpdateDto orderStatusUpdateDto
    ) {
        orderService.updateStatus(id, orderStatusUpdateDto.status());
        return ResponseEntity.ok().build();
    }
}
