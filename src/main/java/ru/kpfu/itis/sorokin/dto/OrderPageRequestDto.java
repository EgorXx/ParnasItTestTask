package ru.kpfu.itis.sorokin.dto;

import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotNull;

public record OrderPageRequestDto(
        String status,

        @NotNull
        @Min(0)
        Integer page,

        @NotNull
        @Min(1)
        Integer size,

        String sort
) {}
