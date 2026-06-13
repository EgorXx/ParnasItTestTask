package ru.kpfu.itis.sorokin.rabbitmq.config;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.core.*;
import org.springframework.amqp.support.converter.JacksonJsonMessageConverter;
import org.springframework.amqp.support.converter.MessageConverter;
import org.springframework.boot.amqp.autoconfigure.RabbitTemplateCustomizer;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import ru.kpfu.itis.sorokin.rabbitmq.properties.RabbitMqProperties;

@Slf4j
@Configuration
@RequiredArgsConstructor
public class RabbitMqConfig {
    private final RabbitMqProperties properties;

    @Bean
    public DirectExchange orderExchange() {
        return new DirectExchange(properties.orderExchange());
    }

    @Bean
    public Queue orderCreatedQueue() {
        return QueueBuilder
                .durable(properties.orderCreatedQueue())
                .deadLetterExchange(properties.orderDlxExchange())
                .deadLetterRoutingKey(properties.orderCreatedDlqRoutingKey())
                .build();
    }

    @Bean
    public Binding orderCreatedBinding() {
        return BindingBuilder
                .bind(orderCreatedQueue())
                .to(orderExchange())
                .with(properties.orderCreatedRoutingKey());
    }

    @Bean
    public MessageConverter messageConverter() {
        return new JacksonJsonMessageConverter();
    }

    @Bean
    public DirectExchange orderDlxExchange() {
        return new DirectExchange(properties.orderDlxExchange());
    }

    @Bean
    public Queue orderCreatedDlq() {
        return QueueBuilder
                .durable(properties.orderCreatedDlq())
                .build();
    }

    @Bean
    public Binding orderCreatedDlqBinding() {
        return BindingBuilder
                .bind(orderCreatedDlq())
                .to(orderDlxExchange())
                .with(properties.orderCreatedDlqRoutingKey());
    }

    @Bean
    public RabbitTemplateCustomizer rabbitTemplateCustomizer() {
        // По хорошему добавил бы Transactional Outbox, где у каждого event был бы status
        // Но для упрощения тут просто логгирую ошибку отправки
        return rabbitTemplate -> {
            rabbitTemplate.setConfirmCallback((correlationData, ack, cause) -> {
                if (ack) {
                    log.info("RabbitMQ accepted message, correlationData={}", correlationData);
                } else {
                    log.error(
                            "RabbitMQ rejected message, correlationData={}, cause={}",
                            correlationData,
                            cause
                    );
                }
            });

            rabbitTemplate.setReturnsCallback(returned -> {
                log.error(
                        "RabbitMQ returned message: exchange={}, routingKey={}, replyCode={}, replyText={}",
                        returned.getExchange(),
                        returned.getRoutingKey(),
                        returned.getReplyCode(),
                        returned.getReplyText()
                );
            });
        };
    }
}
