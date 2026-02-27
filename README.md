# Order Service - DDD Implementation

基于领域驱动设计(DDD)的电商订单服务实现。

## 数据库配置

项目支持三种数据库：

### 1. H2 (默认 - 开发测试)
-内存数据库，无需安装
- 适用于快速开发和测试
-启动后访问H2控制台：http://localhost:8080/h2-console

### 2. MySQL (生产环境推荐)
**环境要求：**
- MySQL 5.7 或更高版本
- 创建数据库：`CREATE DATABASE order_db CHARACTER SET utf8mb4 COLLATE utf8mb4_unicode_ci;`

**配置方法：**
```bash
# 方法1：使用配置文件
mvn spring-boot:run -Dspring.profiles.active=mysql

# 方法2：直接修改application.yml
#取消注释MySQL配置部分，修改用户名和密码
```

### 3. PostgreSQL
**环境要求：**
- PostgreSQL 10 或更高版本
- 创建数据库：`CREATE DATABASE order_db;`

**配置方法：**
```bash
# 使用配置文件
mvn spring-boot:run -Dspring.profiles.active=postgresql

# 或直接修改application.yml
#取消注释PostgreSQL配置部分，修改用户名和密码
```

## 数据库初始化
执行对应的schema文件创建表结构：
- MySQL: `src/main/resources/schema-mysql.sql`
- PostgreSQL: `src/main/resources/schema-postgresql.sql`
- H2: 自动初始化（开发模式）

## 项目结构

```
src/main/java/com/ecommerce/order/
├── OrderServiceApplication.java          # SpringBoot主应用类
├── domain/                               # 领域层
│   ├── model/
│   │   ├── Order.java                    # 订单聚合根 (核心)
│   │   ├── OrderItem.java                # 订单项值对象
│   │   └── OrderStatus.java              # 订单状态枚举
│   └── repository/
│       └── OrderRepository.java          # 订单仓储接口
├── application/                          # 应用层
│   ├── dto/
│   │   ├── CreateOrderRequest.java       # 创建订单请求DTO
│   │   └── OrderResponse.java            # 订单响应DTO
│   └── service/
│       └── OrderApplicationService.java  # 订单应用服务
├── infrastructure/                       # 基础设施层
│   └── persistence/
│       ├── entity/
│       │   ├── OrderEntity.java          # 订单数据实体
│       │   └── OrderItemEntity.java      # 订单项数据实体
│       ├── mapper/
│       │   └── OrderMapper.java          # MyBatis映射器
│       └── OrderRepositoryImpl.java      # 订单仓储实现
└── interfaces/                           # 接口层
    └── rest/
        └── OrderController.java          # REST控制器
```

## 核心设计特点

### 1. DDD聚合根设计
- **Order** 作为聚合根，封装了所有业务逻辑
- 通过行为方法改变状态，禁止直接暴露Setter
- 保证业务不变性（如订单金额不能为负）

### 2. 领域对象特性
```java
// 正确：通过行为方法
order.pay("ALIPAY");

// 错误：禁止直接修改状态
// order.setStatus(OrderStatus.PAID); // 编译错误
```

### 3. 业务不变性保护
- 订单总金额不能为负
- 订单项数量必须大于0
- 已发货/已收货订单不能取消
- 状态变更有严格的业务规则

## 快速开始

### 1. 启动应用
```bash
mvn spring-boot:run
```

### 2. 访问H2控制台
- URL: http://localhost:8080/h2-console
- JDBC URL: jdbc:h2:mem:testdb
- Username: sa
- Password: (留空)

## API接口示例

### 创建订单
```bash
curl -X POST http://localhost:8080/api/orders \
  -H "Content-Type: application/json" \
  -d '{
    "customerId": "CUST_001",
    "shippingAddress": "北京市朝阳区xxx街道xxx号",
    "orderItems": [
      {
        "productId": "PROD_001",
        "productName": "iPhone 14",
        "quantity": 1,
        "unitPrice": 99.99
      },
      {
        "productId": "PROD_002",
        "productName": "AirPods Pro",
        "quantity": 2,
        "unitPrice": 99.99
      }
    ]
  }'
```

### 支付订单
```bash
curl -X POST "http://localhost:8080/api/orders/ORDER_0000000000000001/pay?paymentMethod=ALIPAY"
```

### 发货订单
```bash
curl -X POST "http://localhost:8080/api/orders/ORDER_0000000000000001/ship?trackingNumber=SF1234567890"
```

### 确认收货
```bash
curl -X POST http://localhost:8080/api/orders/ORDER_0000000000000001/deliver
```

### 取消订单
```bash
curl -X POST http://localhost:8080/api/orders/ORDER_0000000000000001/cancel
```

### 查询订单
```bash
# 根据ID查询
curl http://localhost:8080/api/orders/ORDER_0000000000000001

# 根据客户ID查询
curl http://localhost:8080/api/orders/customer/CUST_001

# 根据状态查询
curl http://localhost:8080/api/orders/status/PAID
```

## 核心业务流程

### 订单生命周期
```
PENDING(待支付) → PAID(已支付) → SHIPPED(已发货) → DELIVERED(已收货)
     ↓
  CANCELLED(已取消)
```

### 状态变更规则
1. **待支付** → 只能支付或取消
2. **已支付** → 只能发货或取消
3. **已发货** → 只能确认收货
4. **已收货** → 终态，无法变更
5. **已取消** → 终态，无法变更

## 技术栈

- **Spring Boot 2.7.14**
- **MyBatis 2.3.1**
- **H2 Database** (开发环境)
- **MySQL** (生产环境可选)
- **Lombok**
- **Maven**

## 配置说明

### 开发环境 (H2数据库)
默认使用内存数据库，无需额外配置。

### 生产环境 (MySQL)
1. 修改 `application.yml` 中的数据库配置
2. 执行 `schema.sql` 创建表结构
3. 启动应用

## 测试示例

```
@SpringBootTest
class OrderServiceTest {
    
    @Autowired
    private OrderApplicationService orderService;
    
    @Test
    void testCreateAndProcessOrder() {
        // 1. 创建订单
        CreateOrderRequest request = new CreateOrderRequest();
        request.setCustomerId("TEST_CUST");
        request.setShippingAddress("测试地址");
        
        CreateOrderRequest.OrderItemRequest item = new CreateOrderRequest.OrderItemRequest();
        item.setProductId("TEST_PROD");
        item.setProductName("测试商品");
        item.setQuantity(2);
        item.setUnitPrice(BigDecimal.valueOf(99.99));
        request.setOrderItems(Arrays.asList(item));
        
        OrderResponse order = orderService.createOrder(request);
        assertEquals("PENDING", order.getStatus());
        
        // 2. 支付订单
        OrderResponse paidOrder = orderService.payOrder(order.getOrderId(), "ALIPAY");
        assertEquals("PAID", paidOrder.getStatus());
        
        // 3. 发货
        OrderResponse shippedOrder = orderService.shipOrder(order.getOrderId(), "SF123456");
        assertEquals("SHIPPED", shippedOrder.getStatus());
        
        // 4. 确认收货
        OrderResponse deliveredOrder = orderService.deliverOrder(order.getOrderId());
        assertEquals("DELIVERED", deliveredOrder.getStatus());
    }
}
```

## 数据库兼容性

项目SQL语句已针对三种数据库进行优化，详细兼容性说明请参考 [DATABASE_COMPATIBILITY.md](DATABASE_COMPATIBILITY.md)。

**当前状态**: ✅基础CRUD操作完全兼容
**特殊处理**: 复杂查询和数据库特定函数
**建议**: 保持简单SQL，复杂逻辑用Java处理

## DDD设计原则体现

1. **聚合根封装**: Order聚合根控制所有业务逻辑
2. **值对象**: OrderItem作为不可变值对象
3. **仓储模式**:隐藏数据访问细节
4. **分层架构**: 严格分离领域层、应用层、基础设施层
5. **行为方法**:状态变更通过明确的业务方法完成
6. **不变性保护**: 通过构造函数和验证逻辑保证业务规则

##扩展建议

1. 添加事件驱动架构支持
2.消息队列处理异步操作
3. 添加分布式锁防止并发问题
4. 实现订单超时自动取消功能
5. 添加订单状态机管理
6.支付网关
7. 添加库存服务集成