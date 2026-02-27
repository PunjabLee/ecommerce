package com.ecommerce.order.application.dto;

import lombok.Data;

import javax.validation.constraints.NotBlank;
import javax.validation.constraints.NotNull;
import javax.validation.constraints.Positive;
import java.math.BigDecimal;
import java.util.List;

/**
 * CreateOrderRequest DTO
 * 创建订单请求数据传输对象
 */
@Data
public class CreateOrderRequest {
    
    @NotBlank(message = "Customer ID cannot be blank")
    private String customerId;
    
    @NotBlank(message = "Shipping address cannot be blank")
    private String shippingAddress;
    
    @NotNull(message = "Order items cannot be null")
    private List<OrderItemRequest> orderItems;
    
    @Data
    public static class OrderItemRequest {
        @NotBlank(message = "Product ID cannot be blank")
        private String productId;
        
        @NotBlank(message = "Product name cannot be blank")
        private String productName;
        
        @Positive(message = "Quantity must be positive")
        private Integer quantity;
        
        @NotNull(message = "Unit price cannot be null")
        @Positive(message = "Unit price must be positive")
        private BigDecimal unitPrice;
    }
}