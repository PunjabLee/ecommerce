package com.ecommerce.order.infrastructure.config;

import com.ecommerce.order.infrastructure.statemachine.OrderEvents;
import com.ecommerce.order.infrastructure.statemachine.OrderStates;
import org.springframework.context.annotation.Bean;
import org.springframework.context.annotation.Configuration;
import org.springframework.statemachine.persist.StateMachineRuntimePersister;
import org.springframework.statemachine.service.DefaultStateMachineService;
import org.springframework.statemachine.service.StateMachineService;

/**
 * State Machine Configuration
 * 状态机配置
 */
@Configuration
public class StateMachineConfig {

    @Bean
    public StateMachineService<OrderStates, OrderEvents> stateMachineService(
            StateMachineRuntimePersister<OrderStates, OrderEvents, String> persister) {
        return new DefaultStateMachineService<>(persister);
    }
}