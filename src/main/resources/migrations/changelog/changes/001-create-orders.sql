-- liquibase formatted sql

-- changeset egor:1
CREATE TABLE orders
(
    id            UUID PRIMARY KEY,
    customer_name VARCHAR(255) NOT NULL,
    order_date    TIMESTAMP    NOT NULL,
    status        VARCHAR(20)  NOT NULL,

    CONSTRAINT check_status CHECK ( status IN ('CREATED', 'PROCESSING', 'COMPLETED', 'CANCELED') )
);
