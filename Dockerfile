# ============================================================
# Poetry Forum System - Dockerfile
# ============================================================
# 多阶段构建：第一阶段构建应用，第二阶段运行应用
# ============================================================

# ---------------------------
# 第一阶段：构建阶段
# ---------------------------
FROM maven:3.8.6-openjdk-8-slim AS builder

# 设置工作目录
WORKDIR /app

# 复制 pom.xml 并下载依赖（利用 Docker 缓存层）
COPY pom.xml .
RUN mvn dependency:go-offline -B

# 复制源代码
COPY src ./src

# 构建应用
RUN mvn clean package -DskipTests -B

# ---------------------------
# 第二阶段：运行阶段
# ---------------------------
FROM openjdk:8-jre-slim

# 维护者信息
MAINTAINER Poetry Forum Team <support@poetry-forum.com>

# 设置时区为东八区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 创建应用目录和用户
RUN groupadd -r poetry && useradd -r -g poetry poetry
WORKDIR /app

# 从构建阶段复制 JAR 文件
COPY --from=builder /app/target/poetry-forum-1.0.0.jar poetry-forum.jar

# 创建日志目录
RUN mkdir -p /app/logs && chown -R poetry:poetry /app

# 切换到非root用户
USER poetry

# 暴露端口
EXPOSE 8080 8081

# JVM 参数优化
ENV JAVA_OPTS="-Xms512m -Xmx1024m -XX:+UseG1GC -XX:MaxGCPauseMillis=200 -XX:+HeapDumpOnOutOfMemoryError -XX:HeapDumpPath=/app/logs/heapdump.hprof"

# 健康检查
HEALTHCHECK --interval=30s --timeout=3s --start-period=60s --retries=3 \
  CMD curl -f http://localhost:8080/actuator/health || exit 1

# 启动应用
ENTRYPOINT ["sh", "-c", "java $JAVA_OPTS -Djava.security.egd=file:/dev/./urandom -jar poetry-forum.jar"]

# ============================================================
# 构建命令:
# docker build -t poetry-forum:1.0.0 .
#
# 运行命令:
# docker run -d -p 8080:8080 -p 8081:8081 --name poetry-forum poetry-forum:1.0.0
# ============================================================
