package ru.kpfu.itis.sorokin.mapper;

import org.mapstruct.Mapper;
import ru.kpfu.itis.sorokin.dto.OrderItemResponseDto;
import ru.kpfu.itis.sorokin.entity.OrderItem;

@Mapper(componentModel = "spring")
public interface OrderItemMapper {
    OrderItemResponseDto toResponse(OrderItem orderItem);
}
