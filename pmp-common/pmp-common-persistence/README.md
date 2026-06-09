# pmp-common-persistence

持久层公共模块，包含 MyBatis-Plus 配置、数据库连接池、Redis 等通用数据层组件。

## 模块依赖

```
pmp-common-persistence
    └── pmp-common-core (无框架依赖)
```

## 引入方式

在业务模块的 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-common-persistence</artifactId>
</dependency>
```

## 配置文件

### datasource-shared.yaml

数据源共享配置文件，包含以下配置项：

| 配置项 | 说明 |
|--------|------|
| `DATABASE_HOST` | 数据库主机地址 |
| `DATABASE_PORT` | 数据库端口 |
| `DATABASE_NAME` | 数据库名称 |
| `DATABASE_USERNAME` | 数据库用户名 |
| `DATABASE_PASSWORD` | 数据库密码 |
| `REDIS_HOST` | Redis 主机地址 |
| `REDIS_PORT` | Redis 端口 |
| `REDIS_PASSWORD` | Redis 密码 |
| `REDIS_DATABASE` | Redis 数据库号 |
| `MYBATIS_PLUS_TYPE_ALIASES_PACKAGE` | MyBatis-Plus 类型别名包路径 |

## 使用方式

配置项由 Nacos 配置中心统一管理，在 Nacos 中创建对应配置即可。




