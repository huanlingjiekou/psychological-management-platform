# pmp-common-satoken-gateway

Gateway 层 Sa-Token 认证公共模块，提供统一的 Token 验证和用户信息注入能力。

**设计模式**：单 Token + Redis Session，Token 通过 HttpOnly Cookie 传输。

## 模块依赖

```
pmp-common-satoken-gateway
    ├── pmp-common-gateway
    ├── sa-token-reactor-spring-boot-starter (响应式 Sa-Token)
    ├── sa-token-redis-jackson (Redis JSON 存储)
    ├── commons-pool2 (连接池)
    └── hutool-all (工具类)
```

## 引入方式

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-common-satoken-gateway</artifactId>
</dependency>
```

## 配置文件

### satoken-gateway-shared.yaml

| 配置项 | 说明 | 默认值 |
|--------|------|--------|
| `sa-token.token-name` | Token 名称 | satoken |
| `sa-token.timeout` | Token 有效期（秒） | 7200 (2小时) |
| `sa-token.is-concurrent` | 是否允许并发登录 | true |
| `sa-token.cookie.http-only` | HttpOnly Cookie | true |
| `security.whitelist.paths` | 白名单路径 | 见默认值 |
| `security.blacklist.paths` | 黑名单路径 | 见默认值 |

## 核心组件

### GatewaySecurityFilter

全局过滤器，负责：
- 白名单路径：直接放行
- 黑名单路径：验证 Token
- 其他路径：尝试解析 Token

### 配置类

- `SecurityWhitelistProperties` - 白名单配置
- `SecurityBlacklistProperties` - 黑名单配置

## Header 传递

| Header | 说明 |
|--------|------|
| `X-User-Id` | 用户ID |
| `X-Role` | 角色ID |
| `X-Security-Whitelist` | 白名单标识 |
| `X-Security-Optional` | 可选认证 |

## 注意事项

1. 网关层负责 Token 验证，下游业务层无需再验证 Token
2. 下游服务通过 `UserContext.getUserId()` 获取当前登录用户
3. Redis 连接信息通过 datasource-shared.yaml 配置
