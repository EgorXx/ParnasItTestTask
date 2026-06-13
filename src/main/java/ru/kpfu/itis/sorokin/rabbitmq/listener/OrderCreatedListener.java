package ru.kpfu.itis.sorokin.rabbitmq.listener;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.dto.OrderCreatedMessage;
import ru.kpfu.itis.sorokin.service.OrderProcessingService;

@Slf4j
@Component
@RequiredArgsConstructor
public class OrderCreatedListener {
    private final OrderProcessingService orderProcessingService;

    @RabbitListener(queues = "${app.rabbitmq.order-created-queue}")
    public void handle(OrderCreatedMessage orderCreatedMessage) {
        log.info(
                "Handle order created message: orderId={}, customerName={}, totalAmount={}",
                orderCreatedMessage.orderId(),
                orderCreatedMessage.customerName(),
                orderCreatedMessage.totalAmount()
        );

        orderProcessingService.orderMarkAsProcess(orderCreatedMessage.orderId());
    }
}
