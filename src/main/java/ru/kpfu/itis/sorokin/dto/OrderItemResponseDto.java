package ru.kpfu.itis.sorokin.dto;

import java.math.BigDecimal;

public record OrderItemResponseDto(
        Long id,
        String productName,
        Integer quantity,
        BigDecimal price
) {}