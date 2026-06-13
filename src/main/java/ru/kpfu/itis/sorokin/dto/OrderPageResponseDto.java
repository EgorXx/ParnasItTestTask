package ru.kpfu.itis.sorokin.dto;

import java.util.List;

public record OrderPageResponseDto(
        List<OrderViewDto> content,
        int page,
        int size,
        long totalElements,
        int totalPages
) {}