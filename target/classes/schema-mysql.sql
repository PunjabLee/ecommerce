-- MySQL Database Schema for Order Service
--订单服务MySQL数据库表结构

-- Create database if not exists
CREATE DATABASE IF NOT EXISTS order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;

USE order_db;

--订单表
CREATE TABLE IF NOT EXISTS orders (
    order_id VARCHAR(50) PRIMARY KEY COMMENT '订单ID',
    customer_id VARCHAR(50) NOT NULL COMMENT '客户ID',
    status VARCHAR(20) NOT NULL COMMENT '订单状态',
    total_amount DECIMAL(10,2) NOT NULL DEFAULT 0.00 COMMENT '订单总金额',
    shipping_address TEXT NOT NULL COMMENT '收货地址',
    created_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP COMMENT '创建时间',
    updated_at TIMESTAMP NOT NULL DEFAULT CURRENT_TIMESTAMP ON UPDATE CURRENT_TIMESTAMP COMMENT '更新时间',
    paid_at TIMESTAMP NULL COMMENT '支付时间',
    shipped_at TIMESTAMP NULL COMMENT '发货时间',
    delivered_at TIMESTAMP NULL COMMENT '收货时间',
    
    INDEX idx_customer_id (customer_id),
    INDEX idx_status (status),
    INDEX idx_created_at (created_at)
) COMMENT='订单表';

--订单项表
CREATE TABLE IF NOT EXISTS order_items (
    id BIGINT AUTO_INCREMENT PRIMARY KEY COMMENT '主键ID',
    order_id VARCHAR(50) NOT NULL COMMENT '订单ID',
    product_id VARCHAR(50) NOT NULL COMMENT '商品ID',
    product_name VARCHAR(200) NOT NULL COMMENT '商品名称',
    quantity INT NOT NULL COMMENT '数量',
    unit_price DECIMAL(10,2) NOT NULL COMMENT '单价',
    subtotal DECIMAL(10,2) NOT NULL COMMENT '小计',
    
    INDEX idx_order_id (order_id),
    INDEX idx_product_id (product_id),
    
    FOREIGN KEY (order_id) REFERENCES orders(order_id) ON DELETE CASCADE
) COMMENT='订单项表';

-- 初始化测试数据
INSERT INTO orders (order_id, customer_id, status, total_amount, shipping_address, created_at) VALUES
('ORDER_0000000000000001', 'CUST_001', 'PENDING', 299.97, '北京市朝阳区xxx街道xxx号', NOW()),
('ORDER_0000000000000002', 'CUST_002', 'PAID', 199.98, '上海市浦东新区xxx路xxx号', NOW());

INSERT INTO order_items (order_id, product_id, product_name, quantity, unit_price, subtotal) VALUES
('ORDER_0000000000000001', 'PROD_001', 'iPhone 14', 1, 99.99, 99.99),
('ORDER_0000000000000001', 'PROD_002', 'AirPods Pro', 2, 99.99, 199.98),
('ORDER_0000000000000002', 'PROD_003', 'MacBook Air', 1, 199.98, 199.98);