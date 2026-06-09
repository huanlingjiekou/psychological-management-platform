# pmp-actuator-prometheus 监控模块

## 简介

本模块集成了 Spring Boot Actuator 和 Micrometer Prometheus，用于提供应用程序的健康检查、指标监控和 Prometheus 格式导出功能。

## 功能特性

- **健康检查**：提供 `/actuator/health` 端点
- **指标监控**：提供 `/actuator/metrics` 端点
- **Prometheus 导出**：提供 `/actuator/prometheus` 端点，支持 Prometheus 自动抓取

## 快速开始

### 1. 添加依赖

在需要监控的微服务 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-actuator-prometheus</artifactId>
</dependency>
```

### 2. 配置端点

在微服务的 `application.yml` 中添加以下配置：

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,metrics,prometheus  # 仅暴露必要端点，保证安全
  endpoint:
    health:
      show-details: always  # 显示健康检查详情（生产环境可设为 never）
  metrics:
    tags:
      application: ${spring.application.name}  # 给所有指标打上应用名称标签
```

### 3. 访问端点

启动微服务后，可通过以下地址访问：

| 端点 | 地址 | 说明 |
|------|------|------|
| 健康检查 | `http://localhost:8080/actuator/health` | 查看应用健康状态 |
| 指标列表 | `http://localhost:8080/actuator/metrics` | 查看所有可用指标 |
| 指标详情 | `http://localhost:8080/actuator/metrics/{metricName}` | 查看指定指标详情 |
| Prometheus | `http://localhost:8080/actuator/prometheus` | Prometheus 抓取格式数据 |

## Prometheus 集成

### Prometheus 配置

在 `prometheus.yml` 中添加抓取任务：

```yaml
scrape_configs:
  - job_name: 'pmp-microservices'
    metrics_path: '/actuator/prometheus'
    static_configs:
      - targets:
          - 'pmp-gateway:8080'
          - 'pmp-auth:8081'
          - 'pmp-questionnaire:8082'
          - 'pmp-key-object-tracking:8083'
          - 'pmp-information-management:8084'
    scrape_interval: 15s
```

### 常用 PromQL 查询

```promql
# JVM 内存使用
jvm_memory_used_bytes{application="pmp-auth"}

# HTTP 请求次数
http_server_requests_seconds_count{application="pmp-auth"}

# HTTP 请求延迟
http_server_requests_seconds_sum{application="pmp-auth"}

# 微服务数量
up{application=~"pmp-.*"}
```

## Grafana 集成

### 导入仪表盘

推荐使用以下 Grafana 仪表盘 ID：

- JVM 仪表盘：`12856`
- Spring Boot 仪表盘：`6756`
- Micrometer 仪表盘：`4701`

### 自定义仪表盘

```json
{
  "title": "心理健康管理平台监控",
  "panels": [
    {
      "title": "服务健康状态",
      "type": "stat",
      "targets": [
        {
          "expr": "up{application=~'pmp-.*'}",
          "legendFormat": "{{application}}"
        }
      ]
    },
    {
      "title": "JVM 内存使用",
      "type": "graph",
      "targets": [
        {
          "expr": "jvm_memory_used_bytes{application='$application', area='heap'}",
          "legendFormat": "已使用"
        },
        {
          "expr": "jvm_memory_max_bytes{application='$application', area='heap'}",
          "legendFormat": "最大"
        }
      ]
    }
  ]
}
```

## 安全建议

### 1. 生产环境限制暴露

```yaml
management:
  endpoints:
    web:
      exposure:
        include: health,prometheus  # 仅暴露必要端点
  endpoint:
    health:
      show-details: never  # 不显示健康检查详情
```

### 2. 配置访问限制

通过网关或防火墙限制 `/actuator/**` 端点的访问。

### 3. 敏感信息

Actuator 端点可能暴露系统信息，确保生产环境已通过认证和授权进行保护。

## 自定义指标

### 添加自定义指标

```java
import io.micrometer.core.instrument.MeterRegistry;
import org.springframework.stereotype.Component;

@Component
public class CustomMetrics {

    public CustomMetrics(MeterRegistry registry) {
        // 计数器
        registry.counter("custom.login.success").increment();

        // 计时器
        registry.timer("custom.process.time").record(Duration.ofMillis(100));

        // 仪表
        registry.gauge("custom.queue.size", queue.size());
    }
}
```

## 常见问题

### Q: Prometheus 无法抓取数据？

1. 检查 `/actuator/prometheus` 端点是否可访问
2. 确认 `management.endpoints.web.exposure.include` 包含 `prometheus`
3. 检查 Prometheus 配置的 `metrics_path` 是否正确

### Q: 指标没有应用标签？

确保配置了：
```yaml
management:
  metrics:
    tags:
      application: ${spring.application.name}
```

### Q: 健康检查显示 DOWN？

检查依赖服务（如数据库、Redis）是否正常运行。
