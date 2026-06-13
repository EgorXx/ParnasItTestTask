package ru.kpfu.itis.sorokin.rabbitmq.properties;

import jakarta.validation.constraints.NotBlank;
import org.springframework.boot.context.properties.ConfigurationProperties;
import org.springframework.validation.annotation.Validated;

@Validated
@ConfigurationProperties(prefix = "app.rabbitmq")
public record RabbitMqProperties(
        @NotBlank
        String orderExchange,

        @NotBlank
        String orderCreatedQueue,

        @NotBlank
        String orderCreatedRoutingKey,

        @NotBlank
        String orderDlxExchange,

        @NotBlank
        String orderCreatedDlq,

        @NotBlank
        String orderCreatedDlqRoutingKey
) {}
