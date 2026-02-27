package com.ecommerce.order.infrastructure.statemachine;

import com.ecommerce.order.domain.model.Order;
import com.ecommerce.order.domain.model.OrderStatus;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.messaging.Message;
import org.springframework.messaging.support.MessageBuilder;
import org.springframework.statemachine.StateMachine;
import org.springframework.statemachine.StateMachinePersist;
import org.springframework.statemachine.service.StateMachineService;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.Map;

/**
 * Order State Machine Service
 * 订单状态机服务
 */
@Service
public class OrderStateMachineService {

    @Autowired
    private StateMachineService<OrderStates, OrderEvents> stateMachineService;

    @Autowired
    private StateMachinePersist<OrderStates, OrderEvents, String> stateMachinePersist;

    /**
     * 获取订单状态机实例
     */
    public StateMachine<OrderStates, OrderEvents> getStateMachine(String orderId) {
        return stateMachineService.acquireStateMachine(orderId);
    }

    /**
     * 触发状态转换事件
     */
    public boolean sendEvent(String orderId, OrderEvents event) {
        StateMachine<OrderStates, OrderEvents> stateMachine = getStateMachine(orderId);
        boolean result = stateMachine.sendEvent(MessageBuilder.withPayload(event)
                .setHeader("orderId", orderId)
                .build());
        
        // 持久化状态机状态
        try {
            stateMachinePersist.write(stateMachine, orderId);
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist state machine state", e);
        }
        
        return result;
    }

    /**
     * 根据订单当前状态初始化状态机
     */
    public void initializeStateMachine(Order order) {
        StateMachine<OrderStates, OrderEvents> stateMachine = getStateMachine(order.getOrderId());
        
        // 设置初始状态
        OrderStates initialState = mapOrderStatusToState(order.getStatus());
        stateMachine.getStateMachineAccessor()
                .doWithAllRegions(access -> {
                    access.resetStateMachine(new HashMap<>());
                });
        
        // 恢复到对应状态
        stateMachine.start();
        
        // 持久化状态机状态
        try {
            stateMachinePersist.write(stateMachine, order.getOrderId());
        } catch (Exception e) {
            throw new RuntimeException("Failed to persist state machine state", e);
        }
    }

    /**
     * 映射订单状态到状态机状态
     */
    private OrderStates mapOrderStatusToState(OrderStatus orderStatus) {
        switch (orderStatus) {
            case PENDING:
                return OrderStates.PENDING;
            case PAID:
                return OrderStates.PAID;
            case SHIPPED:
                return OrderStates.SHIPPED;
            case DELIVERED:
                return OrderStates.DELIVERED;
            case CANCELLED:
                return OrderStates.CANCELLED;
            default:
                throw new IllegalArgumentException("Unknown order status: " + orderStatus);
        }
    }
}