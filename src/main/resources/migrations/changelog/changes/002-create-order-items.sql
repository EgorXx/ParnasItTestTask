-- liquibase formatted sql

-- changeset egor:2
CREATE TABLE order_item
(
    id           BIGSERIAL PRIMARY KEY,
    product_name VARCHAR(255)   NOT NULL,
    quantity     INTEGER        NOT NULL,
    price        DECIMAL(10, 2) NOT NULL,
    order_id     UUID           NOT NULL,
    CONSTRAINT fk_order_items_order FOREIGN KEY (order_id) REFERENCES orders (id)
);
