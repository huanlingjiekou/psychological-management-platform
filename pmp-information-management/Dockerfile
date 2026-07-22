# 使用 Java 21 基础镜像
# 请将 <你的镜像仓库地址> 替换为实际的镜像仓库地址，例如：docker.io/library
FROM <你的镜像仓库地址>/eclipse-temurin:21-jre-alpine

# 设置工作目录
WORKDIR /app

# 【安全最佳实践】在容器内部创建 appuser 用户
RUN addgroup -S appgroup && adduser -S appuser -G appgroup
# 创建日志目录并赋予读写权限
RUN mkdir -p /data/logs && chown -R appuser:appgroup /data/logs && chmod 777 /data/logs

# 复制 Maven 构建的 JAR 文件（同时确保文件归属正确）
COPY --chown=appuser:appgroup target/pmp-information-management-*.jar app.jar

# 提取 JVM 参数到环境变量（方便 K8s 部署时动态覆盖）
ENV JAVA_OPTS="-Xms256m -Xmx512m -XX:+UseContainerSupport -XX:MaxRAMPercentage=75.0 -Djava.security.egd=file:/dev/./urandom"

# 切换到非 root 用户
USER appuser

# 【核心修正】JVM 参数必须放在 -jar 前面，并使用 sh -c 解析环境变量
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -jar /app/app.jar"]