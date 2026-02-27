package com.ecommerce.order.infrastructure.lock;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.data.redis.core.script.RedisScript;
import org.springframework.stereotype.Service;

import java.util.Collections;
import java.util.concurrent.TimeUnit;

/**
 * Distributed Lock Service
 * 分布式锁服务
 */
@Service
public class DistributedLockService {
    
    @Autowired
    private StringRedisTemplate redisTemplate;
    
    private static final String LOCK_SCRIPT = 
        "if redis.call('get', KEYS[1]) == ARGV[1] then " +
        "return redis.call('del', KEYS[1]) " +
        "else " +
        "return 0 " +
        "end";
    
    private static final RedisScript<String> RELEASE_LOCK_SCRIPT = 
        new DefaultRedisScript<>(LOCK_SCRIPT, String.class);
    
    /**
     * Acquire lock
     * 获取锁
     */
    public boolean acquireLock(String lockKey, String lockValue, long expireTime) {
        Boolean result = redisTemplate.opsForValue().setIfAbsent(lockKey, lockValue, expireTime, TimeUnit.SECONDS);
        return result != null && result;
    }
    
    /**
     * Release lock
     * 释放锁
     */
    public boolean releaseLock(String lockKey, String lockValue) {
        Object result = redisTemplate.execute(RELEASE_LOCK_SCRIPT, Collections.singletonList(lockKey), lockValue);
        return "1".equals(result.toString());
    }
    
    /**
     * Execute with lock
     * 在锁内执行操作
     */
    public <T> T executeWithLock(String lockKey, String lockValue, long expireTime, Supplier<T> operation) {
        if (acquireLock(lockKey, lockValue, expireTime)) {
            try {
                return operation.get();
            } finally {
                releaseLock(lockKey, lockValue);
            }
        } else {
            throw new RuntimeException("Failed to acquire lock: " + lockKey);
        }
    }
    
    @FunctionalInterface
    public interface Supplier<T> {
        T get();
    }
}