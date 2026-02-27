# 数据库兼容性说明

## SQL语句差异处理

### 1. 当前SQL语句分析

当前的SQL语句在三种数据库中基本兼容：

```sql
--基操作在所有数据库中都兼容
INSERT INTO orders(...) VALUES(...)
UPDATE orders SET ... WHERE order_id = ?
SELECT * FROM orders WHERE ...
DELETE FROM orders WHERE order_id = ?
```

### 2. 数据类型兼容性

| 数据类型 | MySQL | PostgreSQL | H2 |备 |
|---------|-------|------------|----|------|
| VARCHAR |✅ |✅ |✅ |完全兼容 |
| DECIMAL |✅ |✅ |✅ |完全兼容 |
| TIMESTAMP |✅ |✅ |✅ |完全兼容 |
| BIGINT |✅ |✅ |✅ |完全兼容 |
| TEXT |✅ |✅ |✅ |完全兼容 |

### 3.特语法兼容性

#### 时间函数
```sql
-- MySQL
SELECT NOW(), CURRENT_TIMESTAMP();

-- PostgreSQL  
SELECT NOW(), CURRENT_TIMESTAMP;

-- H2
SELECT NOW(), CURRENT_TIMESTAMP();
```
**结论**: 项目中使用Java LocalDateTime，由MyBatis自动处理，无需特殊处理

#### 自增主键
```sql
-- MySQL
id BIGINT AUTO_INCREMENT PRIMARY KEY

-- PostgreSQL
id BIGSERIAL PRIMARY KEY

-- H2
id BIGINT AUTO_INCREMENT PRIMARY KEY
```
**结论**: 实体类中使用`Long id`，数据库层面处理自增

### 4. 当前映射器适配情况

#### 通用兼容的操作✅
- `insertOrder` - 插入订单
- `updateOrder` - 更新订单
- `selectById` -根据ID查询
- `selectByCustomerId` -根据客户ID查询
- `selectByStatus` -根据状态查询
- `deleteById` - 删除订单
- `existsById` -检查存在性
- `insertOrderItem` -插入订单项
- `selectOrderItemsByOrderId` - 查询订单项
- `deleteOrderItemsByOrderId` - 删除订单项

### 5.需要特殊处理的场景

#### 字符串拼接
```sql
-- MySQL
SELECT CONCAT(first_name, ' ', last_name) FROM users;

-- PostgreSQL
SELECT first_name || ' ' || last_name FROM users;

-- H2
SELECT CONCAT(first_name, ' ', last_name) FROM users;
```

#### 分页查询
```sql
-- MySQL
SELECT * FROM orders LIMIT 10 OFFSET 20;

-- PostgreSQL
SELECT * FROM orders LIMIT 10 OFFSET 20;

-- H2
SELECT * FROM orders LIMIT 10 OFFSET 20;
```

### 6.建议的优化策略

#### 1. 使用MyBatis动态SQL
```xml
<select id="getPageOrders" resultType="OrderEntity">
    SELECT * FROM orders
    <where>
        <if test="customerId != null">
            AND customer_id = #{customerId}
        </if>
        <if test="status != null">
            AND status = #{status}
        </if>
    </where>
    ORDER BY created_at DESC
    LIMIT #{limit} OFFSET #{offset}
</select>
```

#### 2. 数据库特定的SQL文件
已创建：
- `OrderMapper-mysql.xml`
- `OrderMapper-postgresql.xml`  
- `OrderMapper-h2.xml`

#### 3. 使用Java 8 Time API
实体类中使用`LocalDateTime`，MyBatis自动处理时间转换

### 7.测试建议

####单元测试
```java
@Test
@ActiveProfiles("mysql")
void testMySQLCompatibility() {
    // MySQL特定测试
}

@Test
@ActiveProfiles("postgresql") 
void testPostgreSQLCompatibility() {
    // PostgreSQL特定测试
}
```

### 8.总结

**当前状态**: ✅基SQL操作完全兼容
**需要关注**:复查询、存储过程、特定数据库函数
**建议**: 
1. 保持简单SQL操作
2. 使用Java处理复杂逻辑
3.特定需求创建数据库特定的mapper文件
4.充利用MyBatis的数据库无关性特性