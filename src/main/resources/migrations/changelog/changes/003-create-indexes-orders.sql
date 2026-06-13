-- liquibase formatted sql

-- changeset egor:3
CREATE INDEX idx_order_date ON orders (order_date);
CREATE INDEX idx_order_status ON orders (status);
CREATE INDEX idx_order_customer_name ON orders (customer_name)