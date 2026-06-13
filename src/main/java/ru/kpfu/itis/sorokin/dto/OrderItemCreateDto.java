package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Positive;

import java.math.BigDecimal;

public record OrderItemCreateDto(
        @NotBlank
        String productName,

        @Min(1)
        Integer quantity,

        @Positive
        BigDecimal price
) {}
