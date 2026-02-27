package com.ecommerce.order;

import com.ecommerce.order.application.dto.CreateOrderRequest;
import com.ecommerce.order.application.dto.OrderResponse;
import com.ecommerce.order.application.service.OrderApplicationService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;

import java.math.BigDecimal;
import java.util.Arrays;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

/**
 * Order Service Integration Test
 * 订单服务集成测试
 */
@SpringBootTest
class OrderServiceIntegrationTest {
    
    @Autowired
    private OrderApplicationService orderService;
    
    @Test
    void testCreateAndProcessOrder() {
        // 1. 创建订单请求
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("TEST_CUSTOMER_001");
        request.setShippingAddress("北京市朝阳区测试街道123号");
        
        // 添加订单项
        CreateOrderRequest.OrderItemRequest item1 = new CreateOrderRequest.OrderItemRequest();
        item1.setProductId("PROD_001");
        item1.setProductName("测试商品1");
        item1.setQuantity(1);
        item1.setUnitPrice(BigDecimal.valueOf(99.99));
        
        CreateOrderRequest.OrderItemRequest item2 = new CreateOrderRequest.OrderItemRequest();
        item2.setProductId("PROD_002");
        item2.setProductName("测试商品2");
        item2.setQuantity(2);
        item2.setUnitPrice(BigDecimal.valueOf(49.99));
        
        request.setOrderItems(Arrays.asList(item1, item2));
        
        // 2. 创建订单
        OrderResponse createdOrder = orderService.createOrder(request);
        
        // 验证创建结果
        assertNotNull(createdOrder.getOrderId());
        assertEquals("TEST_CUSTOMER_001", createdOrder.getCustomerId());
        assertEquals("PENDING", createdOrder.getStatus());
        assertEquals(2, createdOrder.getOrderItems().size());
        assertEquals("北京市朝阳区测试街道123号", createdOrder.getShippingAddress());
        
        // 验证总金额计算正确
        BigDecimal expectedTotal = BigDecimal.valueOf(99.99).add(BigDecimal.valueOf(49.99).multiply(BigDecimal.valueOf(2)));
        assertEquals(0, expectedTotal.compareTo(createdOrder.getTotalAmount()));
        
        String orderId = createdOrder.getOrderId();
        
        // 3. 支付订单
        OrderResponse paidOrder = orderService.payOrder(orderId, "ALIPAY");
        assertEquals("PAID", paidOrder.getStatus());
        assertNotNull(paidOrder.getPaidAt());
        
        // 4. 发货订单
        OrderResponse shippedOrder = orderService.shipOrder(orderId, "SF1234567890");
        assertEquals("SHIPPED", shippedOrder.getStatus());
        assertNotNull(shippedOrder.getShippedAt());
        
        // 5. 确认收货
        OrderResponse deliveredOrder = orderService.deliverOrder(orderId);
        assertEquals("DELIVERED", deliveredOrder.getStatus());
        assertNotNull(deliveredOrder.getDeliveredAt());
        
        // 6. 验证订单查询
        OrderResponse retrievedOrder = orderService.getOrderById(orderId);
        assertEquals(orderId, retrievedOrder.getOrderId());
        assertEquals("DELIVERED", retrievedOrder.getStatus());
    }
    
    @Test
    void testCancelOrder() {
        // 创建订单
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("TEST_CUSTOMER_002");
        request.setShippingAddress("上海市测试地址");
        
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId("PROD_003");
        item.setProductName("可取消商品");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.valueOf(199.99));
        request.setOrderItems(Arrays.asList(item));
        
        OrderResponse order = orderService.createOrder(request);
        String orderId = order.getOrderId();
        
        // 取消订单
        OrderResponse cancelledOrder = orderService.cancelOrder(orderId);
        assertEquals("CANCELLED", cancelledOrder.getStatus());
    }
    
    @Test
    void testInvalidStateTransition() {
        // 创建订单
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("TEST_CUSTOMER_003");
        request.setShippingAddress("测试地址");
        
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId("PROD_004");
        item.setProductName("测试商品");
        item.setQuantity(1);
        item.setUnitPrice(BigDecimal.valueOf(99.99));
        request.setOrderItems(Arrays.asList(item));
        
        OrderResponse order = orderService.createOrder(request);
        String orderId = order.getOrderId();
        
        // 支付订单
        orderService.payOrder(orderId, "WECHAT");
        
        // 尝试再次支付应该失败
        assertThrows(IllegalStateException.class, () -> {
            orderService.payOrder(orderId, "ALIPAY");
        });
    }
    
    @Test
    void testGetOrdersByCustomerId() {
        String customerId = "TEST_CUSTOMER_004";
        
        // 创建多个订单
        CreateOrderRequest request1 = new CreateOrderRequest();
        request1.setCustomerId(customerId);
        request1.setShippingAddress("地址1");
        
        CreateOrderRequest.OrderItemRequest item1 = new CreateOrderRequest.OrderItemRequest();
        item1.setProductId("PROD_005");
        item1.setProductName("商品1");
        item1.setQuantity(1);
        item1.setUnitPrice(BigDecimal.valueOf(50.00));
        request1.setOrderItems(Arrays.asList(item1));
        
        orderService.createOrder(request1);
        
        CreateOrderRequest request2 = new CreateOrderRequest();
        request2.setCustomerId(customerId);
        request2.setShippingAddress("地址2");
        
        CreateOrderRequest.OrderItemRequest item2 = new CreateOrderRequest.OrderItemRequest();
        item2.setProductId("PROD_006");
        item2.setProductName("商品2");
        item2.setQuantity(2);
        item2.setUnitPrice(BigDecimal.valueOf(75.00));
        request2.setOrderItems(Arrays.asList(item2));
        
        orderService.createOrder(request2);
        
        // 查询该客户的所有订单
        List<OrderResponse> orders = orderService.getOrdersByCustomerId(customerId);
        assertTrue(orders.size() >= 2);
        
        // 验证所有订单都属于该客户
        for (OrderResponse order : orders) {
            assertEquals(customerId, order.getCustomerId());
        }
    }
}