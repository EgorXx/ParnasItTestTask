package ru.kpfu.itis.sorokin.converter;

import org.springframework.core.convert.converter.Converter;
import org.springframework.stereotype.Component;
import ru.kpfu.itis.sorokin.entity.OrderStatus;

@Component
public class OrderStatusConverter implements Converter<String, OrderStatus> {
    @Override
    public OrderStatus convert(String source) {
        if (source == null || source.isBlank()) {
            return null;
        }

        return OrderStatus.valueOf(source.toUpperCase());
    }
}
