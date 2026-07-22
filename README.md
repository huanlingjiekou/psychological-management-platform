# 心理健康管理平台 (Psychological Management Platform)

基于微服务架构的心理健康管理平台，采用领域驱动设计（DDD）思想进行服务拆分，提供学生信息管理、重点关注对象追踪、问卷调查、漂流瓶等核心功能。

## 技术栈

| 分类 | 技术 | 版本 | 说明 |
|------|------|------|------|
| 语言 | Java | 21 | 编程语言 |
| 框架 | Spring Boot | 3.4.5 | 应用框架 |
| 微服务 | Spring Cloud | 2024.0.0 | 微服务框架 |
| 微服务 | Spring Cloud Alibaba | 2023.0.3.2 | 阿里巴巴微服务生态 |
| ORM | MyBatis-Plus | 3.5.16 | ORM框架 |
| 数据库 | MySQL | 8.0.33 | 关系型数据库 |
| Redis | Redisson | 3.40.2 | Redis客户端 |
| 认证 | Sa-Token | 1.45.0 | 认证授权框架 |
| API文档 | Knife4j | 4.4.0 | API文档工具 |
| 链路追踪 | SkyWalking | 9.4.0 | 链路追踪 |
| 消息队列 | RabbitMQ | 3.13+ | 异步消息队列 |

## 微服务拆分说明

### 设计理念：领域驱动设计（DDD）

基于业务边界和领域模型进行服务拆分，每个微服务对应一个独立的业务域，拥有自己的数据库和领域逻辑。

### 微服务模块划分

```
psychological-management-platform/
├── pmp-gateway/                   # API网关（接入层）
├── pmp-auth/                      # 认证授权服务（领域：用户域）
├── pmp-information-management/    # 信息管理服务（领域：学生域）
├── pmp-key-object-tracking/       # 重点对象追踪服务（领域：追踪域）
├── pmp-questionnaire/             # 问卷服务（领域：问卷域）
├── pmp-message-in-bottles/        # 漂流瓶服务（领域：消息域）
├── pmp-ai-analysis/               # AI分析服务（领域：分析域）
└── pmp-common/                    # 公共模块
    ├── pmp-common-core/           # 核心工具类
    ├── pmp-common-web/            # Web通用配置
    ├── pmp-common-gateway/        # 网关通用配置
    ├── pmp-common-persistence/    # 持久化工具
    ├── pmp-common-rabbitmq/       # RabbitMQ配置
    ├── pmp-common-satoken-gateway/# Sa-Token网关配置
    └── pmp-common-satoken-web/    # Sa-Token Web配置
```

### 各服务职责说明

#### 1. pmp-gateway（API网关）

- **职责**：统一入口、路由分发、跨域配置、Sa-Token网关鉴权
- **设计原则**：无业务逻辑，仅做流量转发和安全控制
- **核心组件**：`GatewaySecurityFilter`（全局安全过滤器）

#### 2. pmp-auth（认证授权服务）

- **职责**：用户登录/注册、角色权限管理、菜单管理、Sa-Token会话管理
- **领域边界**：用户域（User Domain），负责身份认证和权限控制
- **核心实体**：User、Role、Permission、Menu

#### 3. pmp-information-management（信息管理服务）

- **职责**：学生信息管理、班级信息管理、教师信息管理、学期管理、周次管理
- **领域边界**：学生域（Student Domain），负责基础信息的CRUD和业务规则校验
- **核心实体**：Student、ClassInfo、Teacher、Semester、Week

#### 4. pmp-key-object-tracking（重点对象追踪服务）

- **职责**：重点关注对象管理、周报表管理、家校沟通报告管理
- **领域边界**：追踪域（Tracking Domain），负责重点关注学生的跟踪和报告生成
- **核心业务规则**：周次等差数列校验（1,4,8,12...）、周报表查询限制（最多10个周次）

#### 5. pmp-questionnaire（问卷服务）

- **职责**：问卷模板管理、问卷计划管理、问卷填写、问卷分析
- **领域边界**：问卷域（Questionnaire Domain），负责问卷调查全流程
- **核心实体**：Questionnaire、Question、AnswerRecord

#### 6. pmp-message-in-bottles（漂流瓶服务）

- **职责**：漂流瓶抛送、捞取、回复、审核、交流区
- **领域边界**：消息域（Message Domain），负责匿名心理倾诉功能
- **核心特性**：敏感词审核、风险评估、分布式锁、异步解耦

#### 7. pmp-ai-analysis（AI分析服务）

- **职责**：学生风险等级评估、数据分析、趋势预测
- **领域边界**：分析域（Analysis Domain），负责基于AI的数据分析和决策支持

## 核心业务接口

### API文档访问

启动后访问各服务的 Knife4j/Swagger UI：

| 服务 | 地址 |
|------|------|
| Gateway | `http://localhost:8080/doc.html` |
| Auth | `http://localhost:8081/doc.html` |
| Information Management | `http://localhost:8082/doc.html` |
| Key Object Tracking | `http://localhost:8083/doc.html` |
| Questionnaire | `http://localhost:8084/doc.html` |
| Message in Bottles | `http://localhost:8085/doc.html` |

### API文档截图

![Knife4j API文档](swagger.png)

## 后端工程化亮点

### 1. 全局异常处理机制

基于 `@RestControllerAdvice` 实现统一异常处理，所有异常统一封装为标准响应格式。

**设计亮点**：

- **分层处理**：区分业务异常、参数校验异常、系统异常
- **日志分级**：业务异常记录ERROR级别，系统异常记录完整堆栈
- **统一响应**：所有异常返回统一的 `R<T>` 格式，前端无需特殊处理

```java
@RestControllerAdvice
public class GlobalExceptionAdvice {
    
    @ExceptionHandler(CommonException.class)
    public R<Void> handleCommonException(CommonException e) {
        log.error("业务异常 -> code: {}, message: {}", e.getCode(), e.getMessage());
        return R.fail(e.getCode(), e.getMessage());
    }
    
    @ExceptionHandler(MethodArgumentNotValidException.class)
    public R<Void> handleValidationException(MethodArgumentNotValidException e) {
        String msg = e.getBindingResult().getAllErrors()
                .stream().map(error -> error.getDefaultMessage())
                .collect(Collectors.joining("|"));
        return R.fail(400, msg);
    }
    
    @ExceptionHandler(Exception.class)
    public R<Void> handleException(Exception e) {
        log.error("服务器内部异常 -> ", e);
        return R.fail("服务器内部异常");
    }
}
```

**文件位置**：[GlobalExceptionAdvice.java](pmp-common/pmp-common-web/src/main/java/com/psychological/common/web/config/GlobalExceptionAdvice.java)

### 2. Sa-Token 鉴权方案

采用 **单 Token + Redis Session** 架构，Token 通过 HttpOnly Cookie 传输，网关层统一鉴权。

**设计亮点**：

- **网关层鉴权**：Token 验证在网关完成，下游服务无需重复验证
- **Header 透传**：网关将用户信息通过 Header 传递给下游服务（`X-User-Id`, `X-Role`）
- **白名单机制**：支持配置免登录路径，如注册、登录接口
- **黑名单机制**：支持配置必须登录的路径，确保安全

**核心流程**：

```
前端请求 → GatewaySecurityFilter → Token验证 → 用户信息注入 → 转发到下游服务
```

**文件位置**：[GatewaySecurityFilter.java](pmp-common/pmp-common-satoken-gateway/src/main/java/com/psychological/common/satoken/gateway/filter/GatewaySecurityFilter.java)

### 3. RabbitMQ 异步解耦

在漂流瓶业务中，使用 RabbitMQ 实现审核流程的异步化，提升系统响应速度和吞吐量。

**具体场景**：

#### 场景1：漂流瓶敏感词审核

```
用户抛瓶 → BottleMessageController → 保存漂流瓶 → 发送审核消息 → 立即返回成功
                                                              ↓
                                                  BottleAuditConsumer → 敏感词检测 → 风险评估 → 入池
```

**设计亮点**：

- **同步转异步**：用户抛瓶后立即返回，审核流程异步执行
- **延迟队列**：支持超时延迟消息（30分钟超时后重新入池）
- **消息确认**：开启 `publisher-confirm-type: correlated` 确保消息可靠投递

**关键代码**：

```java
// 生产者 - 发送审核消息
public void sendBottleIdForAudit(String bottleId) {
    rabbitTemplate.convertAndSend(
        RabbitMQConfig.BOTTLE_EXCHANGE,
        RabbitMQConfig.BOTTLE_AUDIT_ROUTING_KEY,
        bottleId
    );
}

// 消费者 - 处理审核
@RabbitListener(queues = RabbitMQConfig.BOTTLE_AUDIT_QUEUE)
public void handleBottleAudit(String bottleId) {
    // 1. 敏感词检测
    boolean qualified = sensitiveWordAuditService.isContentQualified(content);
    // 2. 风险评估
    int riskScore = riskAssessmentService.assessRiskScore(content);
    // 3. 入池处理
    bottlePoolService.addBottleToPool(bottleId, riskLevel);
}
```

**文件位置**：
- [BottleMessageProducer.java](pmp-message-in-bottles/src/main/java/com/psychological/pmpmessageinbottles/mq/producer/BottleMessageProducer.java)
- [BottleAuditConsumer.java](pmp-message-in-bottles/src/main/java/com/psychological/pmpmessageinbottles/mq/consumer/BottleAuditConsumer.java)

### 4. Redis 分布式锁

在漂流瓶捞取场景中，使用 Redis 实现分布式锁，防止同一个漂流瓶被多个用户同时捞取。

**设计亮点**：

- **用户ID作为锁键**：`pmp:msgbot:bottle:lock:user:{userId}`，便于查询用户当前锁定的漂流瓶
- **30分钟超时**：防止锁长期占用，超时后漂流瓶自动重新入池
- **锁值验证**：使用漂流瓶ID作为锁值，解锁时验证是否为自己的锁

**核心流程**：

```
用户捞瓶 → 获取Redis锁（user_id为键，bottle_id为值）→ 捞取漂流瓶 → 30分钟后自动释放/手动释放
```

**关键代码**：

```java
// 锁键前缀
public static final String BOTTLE_LOCK_PREFIX = "pmp:msgbot:bottle:lock:user:";
public static final long TIMEOUT_MINUTES = 30;

// 获取锁：SET pmp:msgbot:bottle:lock:user:{userId} {bottleId} NX EX 1800
// 验证锁：GET pmp:msgbot:bottle:lock:user:{userId} == {bottleId}
// 释放锁：DEL pmp:msgbot:bottle:lock:user:{userId}
```

**文件位置**：[RedisKeyConstants.java](pmp-message-in-bottles/src/main/java/com/psychological/pmpmessageinbottles/utils/RedisKeyConstants.java)

## 核心设计规范

### 代码结构

| 层级 | 说明 | 命名示例 |
|------|------|----------|
| DTO | 数据传输对象 | `UserInfoDTO` |
| VO | 视图对象 | `StudentDetailVO` |
| PO | 持久化对象 | `BottleMessage` |
| Request | 请求参数封装 | `LoginRequest` |
| Service | 业务逻辑层 | `IUserService` |
| Mapper | 数据访问层 | `UserMapper` |

### 命名规范

- 类名使用 PascalCase
- 方法名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE
- 数据库表名使用 snake_case

### 接口设计

- RESTful风格
- GET: 查询
- POST: 创建
- PUT: 更新
- DELETE: 删除

## 注意事项

1. **雪花ID精度问题**: 前端接收ID字段必须使用 `string` 类型
2. **周报表查询限制**: 周次ID列表最多10个元素
3. **家校沟通报告周次校验**: 周次必须落在等差数列(1,4,8,12...)上
4. **敏感信息**: 配置文件中的敏感信息需使用环境变量替换

## 许可证

MIT License
