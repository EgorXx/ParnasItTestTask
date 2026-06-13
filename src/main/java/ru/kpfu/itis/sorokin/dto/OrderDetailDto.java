package ru.kpfu.itis.sorokin.dto;

import ru.kpfu.itis.sorokin.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

public record OrderDetailDto(
        UUID id,
        String customerName,
        LocalDateTime orderDate,
        OrderStatus status,
        List<OrderItemResponseDto> items
) {}
