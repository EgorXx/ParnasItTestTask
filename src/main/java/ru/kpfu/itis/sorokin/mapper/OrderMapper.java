package ru.kpfu.itis.sorokin.mapper;

import org.mapstruct.Mapper;
import ru.kpfu.itis.sorokin.dto.OrderResponseDto;
import ru.kpfu.itis.sorokin.entity.Order;

@Mapper(componentModel = "spring")
public interface OrderMapper {
    OrderResponseDto toResponse(Order order);
}
