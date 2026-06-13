package ru.kpfu.itis.sorokin.dto;

import java.math.BigDecimal;
import java.util.UUID;

public record OrderCreatedMessage(
        UUID orderId,
        String customerName,
        BigDecimal totalAmount
) {}
