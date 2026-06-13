package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.Valid;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotEmpty;

import java.util.List;

public record OrderCreateDto(
        @NotBlank(message = "Имя покупателя не может быть пустым")
        String customerName,

        @NotEmpty
        @Valid
        List<OrderItemCreateDto> items
) {}
