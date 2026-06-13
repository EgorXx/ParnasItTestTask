package ru.kpfu.itis.sorokin.dto;

import java.util.List;

public record OrderPageResponseDto(
        List<OrderResponseDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}