package com.ecommerce.order.example;

import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderItem;
import com.ecommerce.order.domain.model.OrderStatus;

import java.math.BigDecimal;
import java.util.Arrays;

/**
 * DDD Order Example
 * DDD订单示例 - 演示正确的DDD使用方式
 */
public class DDDOrderExample {
    
    public static void main(String[] args) {
        System.out.println("=== DDD Order Aggregate Root Example ===\n");
        
        // 1. 正确的创建方式 - 使用工厂方法
        System.out.println("1. 创建订单 (通过工厂方法)");
        Order order = Order.createOrder(
                "CUST_001",
                Arrays.asList(
                        OrderItem.create("PROD_001", "iPhone 14", 1, BigDecimal.valueOf(99.99)),
                        OrderItem.create("PROD_002", "AirPods Pro", 2, BigDecimal.valueOf(99.99))
                ),
                "北京市朝阳区xxx街道xxx号"
        );
        
        System.out.println("订单创建成功: " + order);
        System.out.println("订单ID: " + order.getOrderId());
        System.out.println("总金额: " + order.getTotalAmount());
        System.out.println("商品数量: " + order.getTotalProductQuantity());
        System.out.println("状态: " + order.getStatus());
        System.out.println();
        
        // 2. 正确的状态变更 - 通过行为方法
        System.out.println("2. 支付订单 (通过行为方法)");
        System.out.println("支付前状态: " + order.getStatus());
        order.pay("ALIPAY");  // 正确：通过行为方法
        System.out.println("支付后状态: " + order.getStatus());
        System.out.println();
        
        // 3. 发货
        System.out.println("3. 发货订单");
        System.out.println("发货前状态: " + order.getStatus());
        order.ship("SF1234567890");
        System.out.println("发货后状态: " + order.getStatus());
        System.out.println();
        
        // 4. 确认收货
        System.out.println("4. 确认收货");
        System.out.println("收货前状态: " + order.getStatus());
        order.deliver();
        System.out.println("收货后状态: " + order.getStatus());
        System.out.println();
        
        // 5. 演示不变性保护
        System.out.println("5. 不变性保护演示");
        try {
            // 尝试创建无效订单项（数量为负数）
            OrderItem invalidItem = OrderItem.create("PROD_003", "无效商品", -1, BigDecimal.valueOf(50.00));
        } catch (Exception e) {
            System.out.println("✓ 不变性保护生效: " + e.getMessage());
        }
        
        try {
            // 尝试在已发货状态下取消订单
            Order shippedOrder = Order.createOrder(
                    "CUST_002",
                    Arrays.asList(OrderItem.create("PROD_004", "测试商品", 1, BigDecimal.valueOf(100.00))),
                    "测试地址"
            );
            shippedOrder.pay("WECHAT");
            shippedOrder.ship("TRACK123");
            shippedOrder.cancel();  // 这会抛出异常
        } catch (Exception e) {
            System.out.println("✓ 业务规则保护生效: " + e.getMessage());
        }
        System.out.println();
        
        // 6. 演示DDD vs 传统方式对比
        System.out.println("6. DDD方式 vs 传统方式对比");
        System.out.println("❌ 传统错误方式:");
        System.out.println("   // order.setStatus(OrderStatus.PAID); // 直接修改状态 - 错误!");
        System.out.println("   // order.setTotalAmount(newAmount);   // 直接修改金额 - 错误!");
        System.out.println();
        
        System.out.println("✅ DDD正确方式:");
        System.out.println("   order.pay(\"ALIPAY\");          // 通过行为方法改变状态");
        System.out.println("   order.addOrderItem(item);     // 通过行为方法添加项");
        System.out.println("   order.updateShippingAddress(newAddress); // 通过行为方法更新");
        System.out.println();
        
        // 7. 聚合根的完整示例
        System.out.println("7. 完整业务流程演示");
        demonstrateCompleteBusinessFlow();
    }
    
    private static void demonstrateCompleteBusinessFlow() {
        System.out.println("\n=== 完整业务流程 ===");
        
        // 创建订单
        Order businessOrder = Order.createOrder(
                "CUSTOMER_123",
                Arrays.asList(
                        OrderItem.create("SKU_001", "商品A", 2, BigDecimal.valueOf(49.99)),
                        OrderItem.create("SKU_002", "商品B", 1, BigDecimal.valueOf(199.99))
                ),
                "上海市浦东新区xxx路xxx号"
        );
        
        System.out.println("步骤1 - 创建订单: " + businessOrder.getStatus());
        System.out.println("   订单金额: " + businessOrder.getTotalAmount());
        System.out.println("   商品数量: " + businessOrder.getTotalProductQuantity());
        
        // 支付
        businessOrder.pay("支付宝");
        System.out.println("步骤2 - 支付成功: " + businessOrder.getStatus());
        
        // 添加新商品（仅在待支付状态下）
        businessOrder.addOrderItem(
                OrderItem.create("SKU_003", "商品C", 1, BigDecimal.valueOf(89.99))
        );
        System.out.println("步骤3 - 添加商品后: " + businessOrder.getStatus());
        System.out.println("   新订单金额: " + businessOrder.getTotalAmount());
        
        // 发货
        businessOrder.ship("SF9876543210");
        System.out.println("步骤4 - 发货完成: " + businessOrder.getStatus());
        
        // 更新地址（已发货后不可更改）
        try {
            businessOrder.updateShippingAddress("新地址");
        } catch (Exception e) {
            System.out.println("步骤5 - 地址更新失败: " + e.getMessage());
        }
        
        // 收货
        businessOrder.deliver();
        System.out.println("步骤6 - 确认收货: " + businessOrder.getStatus());
        
        System.out.println("最终状态: " + businessOrder.getStatus());
        System.out.println("流程完成，订单状态正确变更为: " + businessOrder.getStatus());
    }
}