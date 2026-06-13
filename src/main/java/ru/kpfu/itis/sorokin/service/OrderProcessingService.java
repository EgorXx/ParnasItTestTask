package ru.kpfu.itis.sorokin.service;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.sorokin.entity.Order;
import ru.kpfu.itis.sorokin.entity.OrderStatus;
import ru.kpfu.itis.sorokin.exception.NotFoundException;
import ru.kpfu.itis.sorokin.repository.OrderRepository;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class OrderProcessingService {
    private final OrderRepository orderRepository;

    @Transactional
    public void orderMarkAsProcess(UUID id) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found id: " + id));

        order.setStatus(OrderStatus.PROCESSING);
    }
}
