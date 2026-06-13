package ru.kpfu.itis.sorokin.dto;

public record FieldErrorResponse(
        String field,
        String message
) {
}
