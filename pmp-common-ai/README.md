# pmp-common-ai

AI能力公共模块，集成Spring AI和Spring AI Alibaba，为整个平台提供统一的AI服务能力。

## 技术栈

- **Spring Boot**: 3.4.x
- **Spring AI**: 1.0.0-M6
- **Spring AI Alibaba**: 1.1.2.0

## 模块结构

```
pmp-common-ai
├── pom.xml                    # 父模块，版本管理
└── pmp-ai-starter            # Starter模块，实际依赖引入
    ├── pom.xml
    └── README.md
```

## 功能特性

- 统一管理Spring AI和Spring AI Alibaba依赖版本
- 提供AI服务的基础配置和工具类
- 支持多种AI模型（如通义千问等）
- 统一的异常处理和日志记录

## 使用说明

### 1. 添加依赖

在需要使用AI能力的微服务模块的`pom.xml`中添加以下依赖：

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-ai-starter</artifactId>
</dependency>
```

### 2. 配置示例（application.yml）

```yaml
spring:
  ai:
    openai:
      base-url: ${AI_BASE_URL:https://api.openai.com/v1}
      api-key: ${AI_API_KEY:your-api-key}
      chat:
        model: ${AI_MODEL:gpt-4o}
```

## 版本管理

本模块通过`dependencyManagement`统一管理以下BOM版本：

| BOM | GroupId | ArtifactId | Version |
|-----|---------|------------|---------|
| Spring Boot | org.springframework.boot | spring-boot-dependencies | 3.4.5 |
| Spring AI Alibaba | com.alibaba.cloud.ai | spring-ai-alibaba-bom | 1.1.2.0 |
| Spring AI | org.springframework.ai | spring-ai-bom | 1.0.0-M6 |
