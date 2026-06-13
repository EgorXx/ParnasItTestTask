package ru.kpfu.itis.sorokin.dto;

import java.util.List;

public record ValidationErrorResponse(
        String message,
        List<FieldErrorResponse> errors
) {
}
