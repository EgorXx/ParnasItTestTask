package ru.kpfu.itis.sorokin.rabbitmq.producer;

import lombok.RequiredArgsConstructor;
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.dto.OrderCreatedMessage;
import ru.kpfu.itis.sorokin.rabbitmq.properties.RabbitMqProperties;

@Component
@RequiredArgsConstructor
public class OrderCreatedPublisher {
    private final RabbitTemplate rabbitTemplate;
    private final RabbitMqProperties properties;

    public void publish(OrderCreatedMessage orderCreatedMessage) {
        rabbitTemplate.convertAndSend(
                properties.orderExchange(),
                properties.orderCreatedRoutingKey(),
                orderCreatedMessage
        );
    }
}
