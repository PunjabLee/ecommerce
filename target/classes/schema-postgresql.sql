-- PostgreSQL Database Schema for Order Service
--订单服务PostgreSQL数据库表结构

-- Create database (run this as superuser or with createdb permission)
-- CREATE DATABASE order_db WITH ENCODING 'UTF8';

-- Connect to the database
-- \c order_db

--订单表
CREATE TABLE IF NOT EXISTS orders (
    order_id VARCHAR(50) PRIMARY KEY,
    customer_id VARCHAR(50) NOT NULL,
    status VARCHAR(20) NOT NULL,
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00,
    shipping_address TEXT NOT NULL,
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP,
    paid_at TIMESTAMP NULL,
    shipped_at TIMESTAMP NULL,
    delivered_at TIMESTAMP NULL
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_orders_customer_id ON orders(customer_id);
CREATE INDEX IF NOT EXISTS idx_orders_status ON orders(status);
CREATE INDEX IF NOT EXISTS idx_orders_created_at ON orders(created_at);

--订单项表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGSERIAL PRIMARY KEY,
    order_id VARCHAR(50) NOT NULL,
    product_id VARCHAR(50) NOT NULL,
    product_name VARCHAR(200) NOT NULL,
    quantity INTEGER NOT NULL,
    unit_price DECIMAL(10,2) NOT NULL,
    subtotal DECIMAL(10,2) NOT NULL,
    
    CONSTRAINT fk_order_items_order_id 
        FOREIGN KEY (order_id) 
        REFERENCES orders(order_id) 
        ON DELETE CASCADE
);

-- Create indexes
CREATE INDEX IF NOT EXISTS idx_order_items_order_id ON order_items(order_id);
CREATE INDEX IF NOT EXISTS idx_order_items_product_id ON order_items(product_id);

-- 初始化测试数据
INSERT INTO orders (order_id, customer_id, status, total_amount, shipping_address, created_at) VALUES
('ORDER_0000000000000001', 'CUST_001', 'PENDING', 299.97, '北京市朝阳区xxx街道xxx号', NOW()),
('ORDER_0000000000000002', 'CUST_002', 'PAID', 199.98, '上海市浦东新区xxx路xxx号', NOW())
ON CONFLICT (order_id) DO NOTHING;

INSERT INTO order_items (order_id, product_id, product_name, quantity, unit_price, subtotal) VALUES
('ORDER_0000000000000001', 'PROD_001', 'iPhone 14', 1, 99.99, 99.99),
('ORDER_0000000000000001', 'PROD_002', 'AirPods Pro', 2, 99.99, 199.98),
('ORDER_0000000000000002', 'PROD_003', 'MacBook Air', 1, 199.98, 199.98)
ON CONFLICT DO NOTHING;