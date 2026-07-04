# pmp-common-rabbitmq

RabbitMQ 消息队列公共模块，提供统一的 RabbitMQ 配置和消息发送/接收基础能力。

**推荐使用 RabbitMQ 版本**: `rabbitmq:3.13-management`

## 模块依赖

```
pmp-common-rabbitmq
    ├── pmp-common-core (公共核心模块)
    ├── spring-boot-starter-amqp (Spring AMQP)
    └── lombok (简化代码)
```

## 引入方式

在需要使用 RabbitMQ 的微服务 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-common-rabbitmq</artifactId>
</dependency>
```

## 配置文件

### shared-rabbitmq.yaml (Nacos 共享配置)

在 Nacos 中创建 `shared-rabbitmq.yaml` 配置文件，所有使用 RabbitMQ 的微服务引入此配置。

```yaml
# RabbitMQ 连接配置
spring:
  rabbitmq:
    host: ${RABBITMQ_HOST:localhost}
    port: ${RABBITMQ_PORT:5672}
    username: ${RABBITMQ_USERNAME:guest}
    password: ${RABBITMQ_PASSWORD:guest}
    virtual-host: ${RABBITMQ_VIRTUAL_HOST:/}
    
    # 连接池配置
    connection-timeout: 10000
    requested-heartbeat: 60
    
    # 生产者配置
    publisher-confirm-type: correlated
    publisher-returns: true
    
    # 消费者配置
    listener:
      simple:
        acknowledge-mode: auto
        concurrency: 1
        max-concurrency: 5
        prefetch: 10
```

### 环境变量说明

| 环境变量 | 说明 | 默认值 |
|----------|------|--------|
| `RABBITMQ_HOST` | RabbitMQ 服务器地址 | localhost |
| `RABBITMQ_PORT` | RabbitMQ 端口 | 5672 |
| `RABBITMQ_USERNAME` | 用户名 | guest |
| `RABBITMQ_PASSWORD` | 密码 | guest |
| `RABBITMQ_VIRTUAL_HOST` | 虚拟主机 | / |



## 核心组件

### 1. RabbitTemplate 配置

模块自动配置 `RabbitTemplate`，支持消息确认和返回。

### 2. 消息发送工具类

```java
import org.springframework.amqp.rabbit.core.RabbitTemplate;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQProducer {

    private final RabbitTemplate rabbitTemplate;

    public RabbitMQProducer(RabbitTemplate rabbitTemplate) {
        this.rabbitTemplate = rabbitTemplate;
    }

    /**
     * 发送消息到指定队列
     * @param exchange 交换机名称
     * @param routingKey 路由键
     * @param message 消息内容
     */
    public void sendMessage(String exchange, String routingKey, Object message) {
        rabbitTemplate.convertAndSend(exchange, routingKey, message);
    }
}
```

### 3. 消息消费者示例

```java
import org.springframework.amqp.rabbit.annotation.RabbitListener;
import org.springframework.stereotype.Component;

@Component
public class RabbitMQConsumer {

    @RabbitListener(queues = "example.queue")
    public void handleMessage(String message) {
        // 处理消息
        System.out.println("Received message: " + message);
    }
}
```

## 队列命名规范

| 队列类型 | 命名格式 | 示例 |
|----------|----------|------|
| 普通队列 | `${service-name}.${function}.queue` | `pmp-auth.login.queue` |
| 延迟队列 | `${service-name}.${function}.delay.queue` | `pmp-auth.login.delay.queue` |
| 死信队列 | `${service-name}.${function}.dlq.queue` | `pmp-auth.login.dlq.queue` |

## 交换机类型

| 类型 | 说明 | 使用场景 |
|------|------|----------|
| Direct | 精确匹配路由键 | 点对点消息 |
| Topic | 模式匹配路由键 | 发布/订阅模式 |
| Fanout | 广播到所有绑定队列 | 广播消息 |
| Headers | 根据消息头匹配 | 复杂条件路由 |



```

## 注意事项

1. **消息持久化**：生产环境务必开启队列和消息持久化
2. **死信队列**：配置死信队列处理消费失败的消息
3. **消息重试**：避免无限重试导致消息风暴
4. **连接池配置**：根据业务量调整连接池大小
5. **监控告警**：配置队列长度监控，及时发现消息堆积
