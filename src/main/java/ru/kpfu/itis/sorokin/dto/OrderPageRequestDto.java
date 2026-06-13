package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;
import ru.kpfu.itis.sorokin.entity.OrderStatus;

public record OrderPageRequestDto(
        OrderStatus status,

        @NotNull
        @Min(0)
        Integer page,

        @NotNull
        @Min(1)
        @Max(100)
        Integer size,

        String sort
) {}
