package ru.kpfu.itis.sorokin.service;

import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import ru.kpfu.itis.sorokin.dto.*;
import ru.kpfu.itis.sorokin.entity.Order;
import ru.kpfu.itis.sorokin.entity.OrderItem;
import ru.kpfu.itis.sorokin.entity.OrderStatus;
import ru.kpfu.itis.sorokin.exception.NotFoundException;
import ru.kpfu.itis.sorokin.mapper.OrderItemMapper;
import ru.kpfu.itis.sorokin.mapper.OrderMapper;
import ru.kpfu.itis.sorokin.repository.OrderRepository;

import java.util.List;
import java.util.UUID;

@Service
@RequiredArgsConstructor
@Transactional(readOnly = true)
public class OrderService {
    private final OrderRepository orderRepository;
    private final OrderMapper orderMapper;
    private final OrderItemMapper orderItemMapper;

    @Transactional
    public void create(OrderCreateDto orderCreateDto) {
        List<OrderItem> orderItems = orderCreateDto.items().stream()
                .map(i -> OrderItem.createNew(
                        i.productName(),
                        i.quantity(),
                        i.price())
                ).toList();

        Order order = Order.createNew(
                orderCreateDto.customerName(),
                OrderStatus.CREATED,
                orderItems
        );

        orderRepository.save(order);
    }

    public OrderPageResponseDto getPage(OrderPageRequestDto orderPageRequestDto) {
        OrderStatus orderStatus = orderPageRequestDto.status();

        Pageable pageable = toPageable(
                orderPageRequestDto.page(),
                orderPageRequestDto.size(),
                orderPageRequestDto.sort()
        );

        Page<Order> orders;

        if (orderStatus == null) {
            orders = orderRepository.findAll(pageable);
        } else {
            orders = orderRepository.findByStatus(orderStatus, pageable);
        }

        List<OrderResponseDto> orderViews = orders.stream()
                .map(orderMapper::toResponse)
                .toList();

        return new OrderPageResponseDto(
                orderViews,
                orders.getNumber(),
                orders.getSize(),
                orders.getTotalElements(),
                orders.getTotalPages()
        );
    }

    public String extractSort(String sort) {
        if (sort == null) {
            throw new IllegalArgumentException("Sort is null");
        }

        return switch (sort) {
            case "orderDate" -> sort;
            default -> throw new IllegalArgumentException("Unsupported type of sorting by: " + sort);
        };
    }

    public Pageable toPageable(int page, int size, String sort) {
        return PageRequest.of(
                page,
                size,
                Sort.by(Sort.Direction.DESC, extractSort(sort))
        );
    }

    public OrderDetailDto get(UUID id) {
        Order order = orderRepository.findByIdWithItems(id)
                .orElseThrow(() -> new NotFoundException("Order not found id: " + id));

        List<OrderItemResponseDto> orderItems = order.getOrderItems()
                .stream()
                .map(orderItemMapper::toResponse)
                .toList();

        return new OrderDetailDto(
                order.getId(),
                order.getCustomerName(),
                order.getOrderDate(),
                order.getStatus(),
                orderItems
        );
    }

    @Transactional
    public void updateStatus(UUID id, OrderStatus orderStatus) {
        Order order = orderRepository.findById(id)
                .orElseThrow(() -> new NotFoundException("Order not found id: " + id));

        order.setStatus(orderStatus);
    }
}
