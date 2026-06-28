# 心理健康管理平台 (Psychological Management Platform)

基于微服务架构的心理健康管理平台，提供学生信息管理、重点关注对象追踪、周报表管理、家校沟通报告、问卷调查等功能。

## 技术栈

### 后端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Java | 21 | 编程语言 |
| Spring Boot | 3.4.5 | 应用框架 |
| Spring Cloud | 2024.0.0 | 微服务框架 |
| Spring Cloud Alibaba | 2023.0.3.2 | 阿里巴巴微服务生态 |
| MyBatis-Plus | 3.5.16 | ORM框架 |
| MySQL | 8.0.33 | 关系型数据库 |
| Redisson | 3.40.2 | Redis客户端 |
| Sa-Token | 1.45.0 | 认证授权框架 |
| Knife4j | 4.5.0 | API文档工具 |
| SkyWalking | 9.4.0 | 链路追踪 |
| EasyExcel | 4.0.3 | Excel解析 |
| Nacos | - | 配置中心/服务发现 |

### 前端技术栈

| 技术 | 版本 | 说明 |
|------|------|------|
| Vue | 3.5.32 | 前端框架 |
| TypeScript | 6.0.0 | 类型安全语言 |
| Vue Router | 5.0.4 | 路由管理 |
| Pinia | 3.0.4 | 状态管理 |
| Vite | 8.0.8 | 构建工具 |
| SCSS | - | 样式语言 |
| Axios | 1.16.1 | HTTP客户端 |

## 项目结构

### 后端模块结构

```
psychological-management-platform/
├── pmp-common/                    # 公共模块
│   ├── pmp-common-core/           # 核心工具类
│   ├── pmp-common-web/            # Web通用配置
│   ├── pmp-common-gateway/        # 网关通用配置
│   ├── pmp-common-persistence/    # 持久化工具
│   ├── pmp-common-rabbitmq/       # RabbitMQ配置
│   ├── pmp-common-satoken-gateway/# Sa-Token网关配置
│   ├── pmp-common-satoken-web/    # Sa-Token Web配置
│   ├── pmp-actuator-prometheus/   # 监控指标
│   └── pmp-excel-parsing/         # Excel解析工具
├── pmp-api/                       # 远程调用接口定义
├── pmp-gateway/                   # API网关
├── pmp-auth/                      # 认证授权服务
├── pmp-information-management/    # 信息管理服务
├── pmp-key-object-tracking/       # 重点对象追踪服务
└── pmp-questionnaire/             # 问卷服务
```

### 前端目录结构

```
psychological-management-platform-vue/
├── src/
│   ├── api/                       # API接口定义
│   │   ├── services/              # 服务调用层
│   │   ├── types/                 # 类型定义
│   │   └── utils/                 # 请求工具
│   ├── components/                # 公共组件
│   │   ├── layout/                # 布局组件
│   │   └── StudentDetail/         # 学生详情子组件
│   ├── router/                    # 路由配置
│   ├── stores/                    # 状态管理
│   └── views/                     # 页面视图
└── public/                        # 静态资源
```

## 微服务说明

### 1. pmp-gateway (API网关)

- 统一入口，路由分发
- 跨域配置
- Sa-Token网关鉴权

### 2. pmp-auth (认证授权服务)

- 用户登录/注册
- 角色权限管理
- 菜单管理
- Sa-Token会话管理

### 3. pmp-information-management (信息管理服务)

- 学生信息管理
- 班级信息管理
- 教师信息管理
- 学期管理
- 周次管理

### 4. pmp-key-object-tracking (重点对象追踪服务)

- 重点关注对象管理
- 周报表管理
- 家校沟通报告管理
- 周次等差数列校验

### 5. pmp-questionnaire (问卷服务)

- 问卷模板管理
- 问卷计划管理
- 问卷填写

## 核心业务流程

### 1. 学生信息管理

```
前端请求 → Gateway → InformationManagementService → StudentController → StudentService → StudentMapper → MySQL
```

### 2. 周报表管理

```
前端请求 → Gateway → KeyObjectTrackingService → WeeklyReportController → WeeklyReportService → WeeklyReportMapper → MySQL
```

### 3. 家校沟通报告

```
前端请求 → Gateway → KeyObjectTrackingService → HomeSchoolCommunicationReportController → Service → Validator → Mapper → MySQL
```

## 关键设计规范

### 后端规范

#### 代码结构

- **DTO**: 数据传输对象，用于远程调用和API响应
- **VO**: 视图对象，用于前端展示
- **PO**: 持久化对象，与数据库表映射
- **Request**: 请求参数封装
- **Service**: 业务逻辑层
- **Mapper**: 数据访问层

#### 命名规范

- 类名使用 PascalCase
- 方法名使用 camelCase
- 常量使用 UPPER_SNAKE_CASE
- 数据库表名使用 snake_case

#### 接口设计

- RESTful风格
- GET: 查询
- POST: 创建
- PUT: 更新
- DELETE: 删除

#### 数据校验

- 使用 JSR-380 注解校验
- 自定义校验器处理复杂业务规则

### 前端规范

#### 组件设计

- 使用 Composition API with `<script setup>`
- 组件命名使用 PascalCase
- 数据加载函数以 `load` 开头

#### TypeScript规范

- 严格模式 (strict: true)
- 禁止使用 `any`
- 接口定义使用 `interface`
- Props & Emits 使用纯 TypeScript 类型定义

#### 状态管理

- 全局状态使用 Pinia
- 组件状态使用 ref/reactive

## 部署指南

### 环境要求

- JDK 21+
- Node.js 20.19.0+ 或 22.12.0+
- Maven 3.9+
- Docker 24+
- Docker Compose 2+

### 本地开发

#### 后端启动

```bash
# 1. 进入项目目录
cd psychological-management-platform

# 2. 编译项目
mvn clean package -DskipTests

# 3. 依次启动微服务
cd pmp-gateway
mvn spring-boot:run

cd ../pmp-auth
mvn spring-boot:run

cd ../pmp-information-management
mvn spring-boot:run

cd ../pmp-key-object-tracking
mvn spring-boot:run

cd ../pmp-questionnaire
mvn spring-boot:run
```

#### 前端启动

```bash
# 1. 进入前端目录
cd psychological-management-platform-vue

# 2. 安装依赖
npm install

# 3. 启动开发服务器
npm run dev
```

### Docker Compose 部署

每个微服务目录下包含 `docker-compose.yml`，可单独启动：

```bash
# 启动认证服务
cd pmp-auth
docker-compose up -d

# 启动信息管理服务
cd pmp-information-management
docker-compose up -d
```

### Kubernetes 部署

项目提供 Helm Chart 模板，位于 `script/microservices-template/helm-chart/`：

```bash
# 安装微服务
helm install pmp-auth ./script/microservices-template/helm-chart \
  -f ./script/microservices-template/configs/pmp-auth-values.yaml

helm install pmp-gateway ./script/microservices-template/helm-chart \
  -f ./script/microservices-template/configs/pmp-gateway-values.yaml
```

## 配置管理

### Nacos配置

各微服务配置文件位于 `script/` 目录下，按环境分离：

- **dev**: 开发环境
- **prod**: 生产环境

### 环境变量

使用 `.env` 文件管理环境变量，格式：

```env
NACOS_HOST=<你的Nacos服务器地址>
NACOS_PORT=8848
MYSQL_HOST=<你的MySQL服务器地址>
MYSQL_PORT=3306
```

### 日志配置

- 每个微服务独立日志文件
- 集成 SkyWalking 链路追踪
- 使用 logback-spring.xml 配置日志格式

## API文档

启动后访问各服务的 Swagger UI：

- Gateway: `http://localhost:8080/swagger-ui.html`
- Auth: `http://localhost:8081/swagger-ui.html`
- Information Management: `http://localhost:8082/swagger-ui.html`
- Key Object Tracking: `http://localhost:8083/swagger-ui.html`
- Questionnaire: `http://localhost:8084/swagger-ui.html`

## 链路追踪

集成 SkyWalking，启动后访问：

```
http://<SkyWalking地址>:8080
```

## 监控指标

集成 Prometheus，各服务暴露 `/actuator/prometheus` 端点。

## 日志采集

使用 Filebeat 采集日志到 Elasticsearch，配置文件位于 `script/filebeat-deployment.yaml`。

## 注意事项

1. **雪花ID精度问题**: 前端接收ID字段必须使用 `string` 类型
2. **周报表查询限制**: 周次ID列表最多10个元素
3. **家校沟通报告周次校验**: 周次必须落在等差数列(1,4,8,12...)上
4. **敏感信息**: 配置文件中的敏感信息需使用环境变量替换

## 许可证

MIT License
