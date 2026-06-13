package ru.kpfu.itis.sorokin.controller;

import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Controller;
import org.springframework.ui.Model;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.ModelAttribute;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import ru.kpfu.itis.sorokin.dto.OrderCreateDto;
import ru.kpfu.itis.sorokin.dto.OrderDetailDto;
import ru.kpfu.itis.sorokin.dto.OrderItemCreateDto;
import ru.kpfu.itis.sorokin.dto.OrderPageRequestDto;
import ru.kpfu.itis.sorokin.dto.OrderPageResponseDto;
import ru.kpfu.itis.sorokin.dto.OrderStatusUpdateDto;
import ru.kpfu.itis.sorokin.entity.OrderStatus;
import ru.kpfu.itis.sorokin.service.OrderService;

import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.UUID;

@Controller
@RequiredArgsConstructor
public class OrderWebController {

    private final OrderService orderService;

    @GetMapping("/orders")
    public String list(@RequestParam(required = false) OrderStatus status,
                       @RequestParam(defaultValue = "0") int page,
                       @RequestParam(defaultValue = "10") int size,
                       @RequestParam(defaultValue = "orderDate") String sort,
                       Model model) {
        OrderPageRequestDto request = new OrderPageRequestDto(status, page, size, sort);
        OrderPageResponseDto result = orderService.getPage(request);
        model.addAttribute("page", result);
        model.addAttribute("status", status);
        return "orders/list";
    }

    @GetMapping("/orders/{id}")
    public String detail(@PathVariable UUID id, Model model) {
        OrderDetailDto order = orderService.get(id);
        model.addAttribute("order", order);
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/detail";
    }

    @GetMapping("/orders/new")
    public String newForm(Model model) {
        model.addAttribute("statuses", OrderStatus.values());
        return "orders/new";
    }

    @PostMapping("/orders")
    public String create(@RequestParam String customerName,
                         @RequestParam List<String> productName,
                         @RequestParam List<Integer> quantity,
                         @RequestParam List<BigDecimal> price) {

        List<OrderItemCreateDto> items = new ArrayList<>();
        for (int i = 0; i < productName.size(); i++) {
            String name = productName.get(i);
            Integer qty = quantity.get(i);
            BigDecimal prc = price.get(i);

            if (name == null || name.isBlank() || qty == null || prc == null) {
                continue;
            }

            items.add(new OrderItemCreateDto(name, qty, prc));
        }

        orderService.create(new OrderCreateDto(customerName, items));
        return "redirect:/orders";
    }

    @PostMapping("/orders/{id}/status")
    public String updateStatus(@PathVariable UUID id, @RequestParam OrderStatus status) {
        orderService.updateStatus(id, status);
        return "redirect:/orders/" + id;
    }
}
