package com.ecommerce.order;

import org.mybatis.spring.annotation.MapperScan;
import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.context.annotation.EnableAspectJAutoProxy;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.annotation.EnableAsync;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.statemachine.config.EnableStateMachine;

/**
 * Order Service Application
 * 订单服务主应用类
 */
@SpringBootApplication
@MapperScan("com.ecommerce.order.infrastructure.persistence.mapper")
@EnableScheduling
@EnableAsync
@EnableStateMachine
@EnableAspectJAutoProxy(proxyTargetClass = true)
public class OrderServiceApplication {
    
    public static void main(String[] args) {
        SpringApplication.run(OrderServiceApplication.class, args);
    }
}