# pmp-common-elasticsearch Elasticsearch 模块

## 简介

本模块集成了 Elasticsearch 8.7，提供统一的 Elasticsearch 配置和操作工具，用于在微服务架构中进行全文检索和数据分析。

## 功能特性

- **统一配置**：提供 Elasticsearch 连接配置
- **Repository 支持**：基于 Spring Data Elasticsearch 的数据访问层
- **高级查询**：支持全文检索、聚合查询、高亮显示等
- **索引管理**：提供索引创建、删除、映射管理功能

## 版本信息

- **Elasticsearch 版本**：8.7.1
- **Spring Boot 版本**：3.x
- **Spring Data Elasticsearch 版本**：5.x

## 快速开始

### 1. 添加依赖

在需要使用 Elasticsearch 的微服务 `pom.xml` 中添加依赖：

```xml
<dependency>
    <groupId>com.psychological</groupId>
    <artifactId>pmp-common-elasticsearch</artifactId>
</dependency>
```

### 2. 配置 Nacos

在 Nacos 配置中心添加 `elasticsearch-shared.yaml` 配置引用：

```yaml
spring:
  profiles:
    include: elasticsearch-shared
```

### 3. 创建实体类

使用 `@Document` 注解定义 Elasticsearch 文档：

```java
import org.springframework.data.annotation.Id;
import org.springframework.data.elasticsearch.annotations.Document;
import org.springframework.data.elasticsearch.annotations.Field;
import org.springframework.data.elasticsearch.annotations.FieldType;

@Document(indexName = "student")
public class StudentDocument {

    @Id
    private String id;

    @Field(type = FieldType.Text, analyzer = "ik_max_word", searchAnalyzer = "ik_smart")
    private String name;

    @Field(type = FieldType.Keyword)
    private String studentNo;

    @Field(type = FieldType.Text, analyzer = "ik_max_word")
    private String className;

    @Field(type = FieldType.Integer)
    private Integer gender;

    @Field(type = FieldType.Text)
    private String phoneNumber;
}
```

### 4. 创建 Repository

继承 `ElasticsearchRepository`：

```java
import org.springframework.data.elasticsearch.repository.ElasticsearchRepository;

public interface StudentRepository extends ElasticsearchRepository<StudentDocument, String> {
}
```

### 5. 使用 Repository

```java
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

@Service
@RequiredArgsConstructor
public class StudentSearchService {

    private final StudentRepository studentRepository;

    public Iterable<StudentDocument> searchByName(String name) {
        return studentRepository.search(
            QueryBuilders.matchQuery("name", name)
        );
    }
}
```

## 配置说明

### Elasticsearch 配置

```yaml
spring:
  data:
    elasticsearch:
      repositories:
        enabled: true
      cluster-name: elasticsearch
      cluster-nodes: ${ELASTICSEARCH_HOST}:${ELASTICSEARCH_PORT}
      properties:
        transport:
          tcp:
            connect_timeout: 10s
```

### 环境变量

| 变量名 | 默认值 | 说明 |
|--------|--------|------|
| ELASTICSEARCH_HOST | localhost | Elasticsearch 主机地址 |
| ELASTICSEARCH_PORT | 9200 | Elasticsearch HTTP 端口 |
| ELASTICSEARCH_USERNAME | elastic | Elasticsearch 用户名 |
| ELASTICSEARCH_PASSWORD | changeme | Elasticsearch 密码 |

## 高级查询示例

### 全文检索

```java
import org.elasticsearch.index.query.QueryBuilders;
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;
import org.springframework.data.elasticsearch.core.SearchHits;

public SearchHits<StudentDocument> search(String keyword) {
    return elasticsearchOperations.search(
        QueryBuilders.multiMatchQuery(keyword, "name", "className"),
        StudentDocument.class
    );
}
```

### 聚合查询

```java
import org.elasticsearch.search.aggregations.AggregationBuilders;

public AggregationPage<StudentDocument> searchWithAggregation() {
    NativeSearchQuery query = new NativeSearchQueryBuilder()
        .withQuery(QueryBuilders.matchAllQuery())
        .addAggregation(AggregationBuilders.terms("gender_count").field("gender"))
        .build();
    
    return elasticsearchOperations.query(query, response -> {
        // 处理聚合结果
    });
}
```

### 高亮显示

```java
import org.elasticsearch.search.fetch.subphase.highlight.HighlightBuilder;

public SearchHits<StudentDocument> searchWithHighlight(String keyword) {
    NativeSearchQuery query = new NativeSearchQueryBuilder()
        .withQuery(QueryBuilders.matchQuery("name", keyword))
        .withHighlightFields(
            new HighlightBuilder.Field("name").preTags("<em>").postTags("</em>")
        )
        .build();
    
    return elasticsearchOperations.search(query, StudentDocument.class);
}
```

## 索引管理

### 创建索引

```java
import org.springframework.data.elasticsearch.core.ElasticsearchOperations;

public void createIndex() {
    if (!elasticsearchOperations.indexOps(StudentDocument.class).exists()) {
        elasticsearchOperations.indexOps(StudentDocument.class).create();
        elasticsearchOperations.indexOps(StudentDocument.class).putMapping(
            elasticsearchOperations.indexOps(StudentDocument.class).createMapping()
        );
    }
}
```

### 删除索引

```java
public void deleteIndex() {
    elasticsearchOperations.indexOps(StudentDocument.class).delete();
}
```

## 注意事项

### 1. 版本兼容性

- Elasticsearch 8.x 需要 Java 17+
- 客户端版本必须与服务端版本保持一致（8.7.1）

### 2. 安全配置

生产环境请确保配置了 Elasticsearch 安全认证：

```yaml
spring:
  data:
    elasticsearch:
      username: ${ELASTICSEARCH_USERNAME}
      password: ${ELASTICSEARCH_PASSWORD}
```

### 3. IK 分词器

建议安装 IK 分词器以支持中文全文检索：

```bash
# 安装 IK 分词器（与 ES 版本一致）
bin/elasticsearch-plugin install https://github.com/infinilabs/analysis-ik/releases/download/v8.7.1/elasticsearch-analysis-ik-8.7.1.zip
```

### 4. 连接池配置

```yaml
spring:
  data:
    elasticsearch:
      properties:
        http:
          client:
            max-connections: 100
            max-connections-per-route: 50
            connect-timeout: 10000
            socket-timeout: 60000
```

## 常见问题

### Q: 连接 Elasticsearch 失败？

1. 检查 Elasticsearch 服务是否启动
2. 确认 `ELASTICSEARCH_HOST` 和 `ELASTICSEARCH_PORT` 配置正确
3. 检查网络连接和防火墙设置
4. 确认 Elasticsearch 版本与客户端版本一致

### Q: 中文检索效果不佳？

1. 安装 IK 分词器
2. 在字段上配置 `analyzer = "ik_max_word"`
3. 使用 `match_query` 而非 `term_query`

### Q: 索引不存在？

确保已调用 `createIndex()` 方法创建索引，或配置 `create-index: true`：

```yaml
spring:
  data:
    elasticsearch:
      repositories:
        create-index: true
```