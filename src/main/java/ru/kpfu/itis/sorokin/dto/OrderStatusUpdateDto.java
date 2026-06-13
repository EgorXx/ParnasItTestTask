package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.constraints.NotBlank;

public record OrderStatusUpdateDto(@NotBlank String status) {}
