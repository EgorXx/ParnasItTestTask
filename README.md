# Order Processing Microservice

Микросервис обработки заказов. Стек: Java, Spring Boot, PostgreSQL, RabbitMQ, Liquibase.

## Архитектура

![img.png](architecture.png)

**Слои:** Controller (REST + Web) → Service → Repository → Entity / Liquibase  
**Маппинг:** MapStruct (OrderMapper, OrderItemMapper)  
**Метрики:** Actuator + Micrometer  
**Документация:** Springdoc OpenAPI (Swagger UI по `/swagger-ui/index.html`)

## Запуск

### 1. Конфигурация

Скопировать `.env.dist` в `.env` (в корне проекта) и заполнить необходимыми данными:


### 2. Docker — PostgreSQL и RabbitMQ

```bash
docker-compose up -d
```

### 3. Сборка и запуск приложения

```bash
./gradlew bootRun
```

Или

Просто запустить  класс Application в пакете src/main/java/ru/kpfu/itis/sorokin

Приложение стартует на `http://localhost:8080`.

Liquibase автоматически создаст схему БД при старте.

## curl-примеры

### Создать заказ

```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerName": "Артур",
    "items": [
      {"productName": "Книга",  "quantity": 2, "price": 500.00},
      {"productName": "Ручка",  "quantity": 3, "price": 100.00}
    ]
  }'
# → 201 Created
```

### Список заказов

```bash
# Все
curl http://localhost:8080/api/orders?page=0&size=10

# С фильтром по статусу
curl http://localhost:8080/api/orders?status=CREATED&page=0&size=5

# С сортировкой
curl http://localhost:8080/api/orders?sort=orderDate&page=0&size=10
```

### Заказ по ID

```bash
curl http://localhost:8080/api/orders/{id}
# → 200: { "id": "...", "customerName": "...", "items": [...] }
```

### Сменить статус

```bash
curl -X PUT http://localhost:8080/api/orders/{id}/status \
  -H "Content-Type: application/json" \
  -d '{"status": "completed"}'
# → 200 OK
```

## Web-интерфейс

После запуска доступен по адресам:

| URL | Страница |
|---|---|
| `/orders` | Список заказов с фильтром и пагинацией |
| `/orders/new` | Форма создания заказа |
| `/orders/{id}` | Детали заказа + смена статуса |

## Swagger UI

```
http://localhost:8080/swagger-ui/index.html
```

OpenAPI-спек: `http://localhost:8080/v3/api-docs`

## Actuator

```
http://localhost:8080/actuator/health
http://localhost:8080/actuator/metrics
```
