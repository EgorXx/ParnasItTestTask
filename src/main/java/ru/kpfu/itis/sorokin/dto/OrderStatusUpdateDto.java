package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.constraints.NotNull;
import ru.kpfu.itis.sorokin.entity.OrderStatus;

public record OrderStatusUpdateDto(
        @NotNull OrderStatus status
) {}
