package ru.kpfu.itis.sorokin.integration;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.context.annotation.Import;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import ru.kpfu.itis.sorokin.entity.Order;
import ru.kpfu.itis.sorokin.entity.OrderStatus;
import ru.kpfu.itis.sorokin.integration.config.TestcontainersConfiguration;
import ru.kpfu.itis.sorokin.repository.OrderRepository;

import java.time.Duration;
import java.util.UUID;

import static org.assertj.core.api.Assertions.assertThat;
import static org.awaitility.Awaitility.await;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
@Import(TestcontainersConfiguration.class)
class OrderIntegrationTest {
    @Autowired
    MockMvc mockMvc;

    @Autowired
    OrderRepository orderRepository;

    @Test
    void shouldCreateOrderAndProcessViaRabbitMq() throws Exception {
        String json = """
            {
                "customerName": "Артур",
                "items": [
                    {"productName": "Книга", "quantity": 2, "price": 500.00},
                    {"productName": "Ручка", "quantity": 3, "price": 100.00}
                ]
            }
            """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isCreated());

        UUID orderId = orderRepository.findAll().get(0).getId();

        // Проверка сохранения в БД
        Order saved = orderRepository.findByIdWithItems(orderId).orElseThrow();
        assertThat(saved.getCustomerName()).isEqualTo("Артур");
        assertThat(saved.getOrderItems()).hasSize(2);
        assertThat(saved.getOrderDate()).isNotNull();

        // Проверка обработки сообщения слушателем
        await()
                .atMost(Duration.ofSeconds(10))
                .pollInterval(Duration.ofMillis(500))
                .untilAsserted(() -> {
                    Order updated = orderRepository.findById(orderId).orElseThrow();
                    assertThat(updated.getStatus()).isEqualTo(OrderStatus.PROCESSING);
                });
    }



    @Test
    void shouldReturn400WhenCustomerNameIsBlank() throws Exception {
        String json = """
                {
                    "customerName": "",
                    "items": [
                        {"productName": "Книга", "quantity": 2, "price": 500.00}
                    ]
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.message").isNotEmpty());
    }

    @Test
    void shouldReturn400WhenItemsAreEmpty() throws Exception {
        String json = """
                {
                    "customerName": "Артур",
                    "items": []
                }
                """;

        mockMvc.perform(post("/api/orders")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(json))
                .andExpect(status().isBadRequest());
    }
}
