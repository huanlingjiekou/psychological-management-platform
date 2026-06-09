# pmp-common-satoken-web

Web 层 Sa-Token 认证公共模块，提供用户信息拦截器和上下文工具，用于从网关 Header 中提取用户信息并注入到 ThreadLocal。

**特性**：单 Token + Redis Session 模式，JSON 序列化存储。

## 模块依赖

```
pmp-common-satoken-web
    ├── pmp-common-web
    ├── sa-token-spring-boot3-starter (Sa-Token 核心)
    ├── sa-token-redis-jackson (Redis JSON 存储)
    ├── jackson-databind (JSON 序列化)
    ├── commons-pool2 (连接池)
    └── hutool-all (工具类)
```

## 引入方式

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-common-satoken-web</artifactId>
</dependency>
```

## 配置文件

### satoken-shared.yaml

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `sa-token.token-name` | Token 名称 | satoken |
| `sa-token.timeout` | Token 有效期（秒） | 7200 (2小时) |
| `sa-token.is-concurrent` | 是否允许并发登录 | true |
| `sa-token.token-style` | Token 风格 | uuid |
| `spring.redis.*` | Redis 连接配置 | 见默认值 |

## 核心组件

### 1. UserContext

```java
Long userId = UserContext.getUserId();
Long roleId = UserContext.getRole();
```

### 2. UserInfoInterceptor

自动从 Header 提取用户信息：
- `X-User-Id`: 用户ID
- `X-Role`: 角色ID

### 3. WebMvcConfig

注册拦截器到所有路径。

## 使用方式

```java
@Service
public class UserService {
    public void doSomething() {
        Long userId = UserContext.getUserId();
        Long roleId = UserContext.getRole();
    }
}
```

## 注意事项

1. 本模块仅负责从 Header 提取用户信息，不处理 Token 验证
2. 异步线程中使用时需要手动传递用户信息
3. UserContext 会在请求结束后自动清理
