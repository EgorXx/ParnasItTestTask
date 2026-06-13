package ru.kpfu.itis.sorokin.service;

import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.mockito.InOrder;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import ru.kpfu.itis.sorokin.dto.OrderCreateDto;
import ru.kpfu.itis.sorokin.dto.OrderCreatedMessage;
import ru.kpfu.itis.sorokin.dto.OrderDetailDto;
import ru.kpfu.itis.sorokin.dto.OrderItemCreateDto;
import ru.kpfu.itis.sorokin.dto.OrderItemResponseDto;
import ru.kpfu.itis.sorokin.dto.OrderPageRequestDto;
import ru.kpfu.itis.sorokin.dto.OrderPageResponseDto;
import ru.kpfu.itis.sorokin.dto.OrderResponseDto;
import ru.kpfu.itis.sorokin.entity.Order;
import ru.kpfu.itis.sorokin.entity.OrderItem;
import ru.kpfu.itis.sorokin.entity.OrderStatus;
import ru.kpfu.itis.sorokin.exception.NotFoundException;
import ru.kpfu.itis.sorokin.mapper.OrderItemMapper;
import ru.kpfu.itis.sorokin.mapper.OrderMapper;
import ru.kpfu.itis.sorokin.rabbitmq.producer.OrderCreatedPublisher;
import ru.kpfu.itis.sorokin.repository.OrderRepository;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.inOrder;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class OrderServiceTest {
    @Mock
    private OrderRepository orderRepository;

    @Mock
    private OrderMapper orderMapper;

    @Mock
    private OrderItemMapper orderItemMapper;

    @Mock
    private OrderCreatedPublisher orderCreatedPublisher;

    @InjectMocks
    private OrderService orderService;

    @Test
    public void shouldSaveOrderWithCreatedStatusAndPublishMessageWithCorrectTotalAmount() {
        OrderCreateDto dto = new OrderCreateDto(
                "Артур",
                List.of(
                        new OrderItemCreateDto("Книга", 2, new BigDecimal("500.00")),
                        new OrderItemCreateDto("Ручка", 3, new BigDecimal("100.00"))
                )
        );

        orderService.create(dto);

        ArgumentCaptor<Order> captorOrder =
                ArgumentCaptor.forClass(Order.class);

        ArgumentCaptor<OrderCreatedMessage> captorOrderMessage =
                ArgumentCaptor.forClass(OrderCreatedMessage.class);

        // В базу сохранен Order с корректными полями
        verify(orderRepository).saveAndFlush(captorOrder.capture());

        // В publisher отправлен OrderCreatedMessage с корректными полями
        verify(orderCreatedPublisher).publish(captorOrderMessage.capture());

        Order savedOrder = captorOrder.getValue();

        assertEquals("Артур", savedOrder.getCustomerName());
        assertEquals(OrderStatus.CREATED, savedOrder.getStatus());
        assertEquals(2, savedOrder.getOrderItems().size());

        OrderCreatedMessage orderCreatedMessage = captorOrderMessage.getValue();

        assertEquals("Артур", orderCreatedMessage.customerName());
        assertEquals(new BigDecimal("1300.00"), orderCreatedMessage.totalAmount());
    }

    @Test
    public void shouldCalculateTotalAmountForSingleItem() {
        OrderCreateDto dto = new OrderCreateDto(
                "Иван",
                List.of(new OrderItemCreateDto("Ноутбук", 1, new BigDecimal("99999.99")))
        );

        orderService.create(dto);

        ArgumentCaptor<OrderCreatedMessage> messageCaptor =
                ArgumentCaptor.forClass(OrderCreatedMessage.class);
        verify(orderCreatedPublisher).publish(messageCaptor.capture());

        assertThat(messageCaptor.getValue().totalAmount())
                .isEqualByComparingTo(new BigDecimal("99999.99"));
    }

    @Test
    public void shouldSaveBeforePublish() {
        OrderCreateDto dto = new OrderCreateDto(
                "Петя",
                List.of(new OrderItemCreateDto("Хлеб", 1, new BigDecimal("50.00")))
        );

        orderService.create(dto);

        InOrder inOrder = inOrder(orderRepository, orderCreatedPublisher);
        inOrder.verify(orderRepository).saveAndFlush(any());
        inOrder.verify(orderCreatedPublisher).publish(any());
    }

    @Test
    public void shouldCallFindAllWhenStatusIsNull() {
        OrderPageRequestDto request = new OrderPageRequestDto(null, 0, 10, null);

        Order order = Order.createNew("Анна", OrderStatus.CREATED, List.of());
        Page<Order> page = new PageImpl<>(
                List.of(order),
                PageRequest.of(0, 10, Sort.by(Sort.Direction.DESC, "orderDate")),
                1
        );

        when(orderRepository.findAll(any(Pageable.class))).thenReturn(page);
        when(orderMapper.toResponse(order)).thenReturn(
                new OrderResponseDto(order.getId(), "Анна", order.getOrderDate(), OrderStatus.CREATED)
        );

        OrderPageResponseDto result = orderService.getPage(request);

        verify(orderRepository).findAll(any(Pageable.class));
        verify(orderRepository, never()).findByStatus(any(), any());
        assertThat(result.content()).hasSize(1);
        assertThat(result.page()).isEqualTo(0);
        assertThat(result.size()).isEqualTo(10);
        assertThat(result.totalElements()).isEqualTo(1);
        assertThat(result.totalPages()).isEqualTo(1);
    }

    @Test
    public void shouldCallFindByStatusWhenStatusIsProvided() {
        OrderPageRequestDto request = new OrderPageRequestDto(OrderStatus.CREATED, 0, 5, null);

        Order order = Order.createNew("Борис", OrderStatus.CREATED, List.of());
        Page<Order> page = new PageImpl<>(
                List.of(order), PageRequest.of(0, 5), 1
        );

        when(orderRepository.findByStatus(eq(OrderStatus.CREATED), any())).thenReturn(page);
        when(orderMapper.toResponse(order)).thenReturn(
                new OrderResponseDto(order.getId(), "Борис", order.getOrderDate(), OrderStatus.CREATED)
        );

        OrderPageResponseDto result = orderService.getPage(request);

        verify(orderRepository).findByStatus(eq(OrderStatus.CREATED), any());
        verify(orderRepository, never()).findAll(any(Pageable.class));
        assertThat(result.content()).hasSize(1);
    }

    @Test
    public void shouldReturnSecondPageMetadata() {
        OrderPageRequestDto request = new OrderPageRequestDto(null, 1, 2, null);

        Page<Order> page = new PageImpl<>(
                List.of(), PageRequest.of(1, 2), 15
        );

        when(orderRepository.findAll(any(Pageable.class))).thenReturn(page);

        OrderPageResponseDto result = orderService.getPage(request);

        assertThat(result.page()).isEqualTo(1);
        assertThat(result.size()).isEqualTo(2);
        assertThat(result.totalElements()).isEqualTo(15);
        assertThat(result.totalPages()).isEqualTo(8);
    }

    @Test
    public void shouldThrowWhenUnknownSortField() {
        OrderPageRequestDto request = new OrderPageRequestDto(null, 0, 10, "customerName");

        assertThatThrownBy(() -> orderService.getPage(request))
                .isInstanceOf(IllegalArgumentException.class)
                .hasMessageContaining("customerName");
    }

    @Test
    public void shouldReturnOrderDetailWithItems() {
        UUID id = UUID.randomUUID();

        OrderItem item1 = OrderItem.createNew("Карандаш", 10, new BigDecimal("20.00"));
        OrderItem item2 = OrderItem.createNew("Ластик", 5, new BigDecimal("30.00"));
        Order order = Order.createNew("Диана", OrderStatus.CREATED, List.of(item1, item2));

        when(orderRepository.findByIdWithItems(id)).thenReturn(Optional.of(order));
        when(orderItemMapper.toResponse(item1)).thenReturn(
                new OrderItemResponseDto(item1.getId(), "Карандаш", 10, new BigDecimal("20.00"))
        );
        when(orderItemMapper.toResponse(item2)).thenReturn(
                new OrderItemResponseDto(item2.getId(), "Ластик", 5, new BigDecimal("30.00"))
        );

        OrderDetailDto result = orderService.get(id);

        assertThat(result.id()).isEqualTo(order.getId());
        assertThat(result.customerName()).isEqualTo("Диана");
        assertThat(result.status()).isEqualTo(OrderStatus.CREATED);
        assertThat(result.items()).hasSize(2);
        assertThat(result.items().get(0).productName()).isEqualTo("Карандаш");
        assertThat(result.items().get(1).productName()).isEqualTo("Ластик");
    }

    @Test
    public void shouldThrowNotFoundExceptionOnGet() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findByIdWithItems(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.get(id))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(id.toString());
    }

    @Test
    public void shouldUpdateOrderStatus() {
        UUID id = UUID.randomUUID();
        Order order = Order.createNew("Елена", OrderStatus.CREATED, List.of());

        when(orderRepository.findById(id)).thenReturn(Optional.of(order));

        orderService.updateStatus(id, OrderStatus.PROCESSING);

        assertEquals(OrderStatus.PROCESSING, order.getStatus());
    }

    @Test
    public void shouldThrowNotFoundExceptionOnUpdateStatus() {
        UUID id = UUID.randomUUID();
        when(orderRepository.findById(id)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> orderService.updateStatus(id, OrderStatus.CANCELED))
                .isInstanceOf(NotFoundException.class)
                .hasMessageContaining(id.toString());
    }
}
