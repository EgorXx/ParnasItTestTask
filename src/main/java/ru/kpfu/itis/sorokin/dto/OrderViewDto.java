package ru.kpfu.itis.sorokin.dto;

import ru.kpfu.itis.sorokin.entity.OrderStatus;

import java.time.LocalDateTime;
import java.util.UUID;

public record OrderViewDto(
        UUID id,
        String customerName,
        LocalDateTime orderDate,
        OrderStatus status
) {}
