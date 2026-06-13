package ru.kpfu.itis.sorokin.controller;

import lombok.extern.slf4j.Slf4j;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.MethodArgumentNotValidException;
import org.springframework.web.bind.annotation.ControllerAdvice;
import org.springframework.web.bind.annotation.ExceptionHandler;
import ru.kpfu.itis.sorokin.dto.ApiExceptionResponse;
import ru.kpfu.itis.sorokin.dto.FieldErrorResponse;
import ru.kpfu.itis.sorokin.dto.ValidationErrorResponse;
import ru.kpfu.itis.sorokin.exception.NotFoundException;

import java.util.List;

@Slf4j
@ControllerAdvice
public class ApiExceptionHandler {
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public ResponseEntity<ValidationErrorResponse> handleValidation(
            MethodArgumentNotValidException ex
    ) {
        List<FieldErrorResponse> errors = ex.getBindingResult()
                .getFieldErrors()
                .stream()
                .map(error -> new FieldErrorResponse(
                        error.getField(),
                        error.getDefaultMessage()
                ))
                .toList();

        return ResponseEntity
                .badRequest()
                .body(new ValidationErrorResponse("Validation failed", errors));
    }

    @ExceptionHandler(IllegalArgumentException.class)
    public ResponseEntity<ApiExceptionResponse> illegalArgument(IllegalArgumentException e) {
        return ResponseEntity.badRequest()
                .body(new ApiExceptionResponse(e.getMessage()));
    }

    @ExceptionHandler(NotFoundException.class)
    public ResponseEntity<Void> notFound(NotFoundException e) {
        return ResponseEntity.notFound().build();
    }

    @ExceptionHandler(Exception.class)
    public ResponseEntity<ApiExceptionResponse> general(Exception e) {
        log.error("Something went wrong: message={}", e.getMessage());
        return ResponseEntity.internalServerError()
                .body(new ApiExceptionResponse("Internal server error"));
    }
}
