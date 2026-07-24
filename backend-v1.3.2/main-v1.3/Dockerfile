# ============================================================
# 校园跑腿系统 - Dockerfile (多阶段构建)
# ============================================================

# ---- Stage 1: Maven 构建 ----
FROM maven:3.8.6-openjdk-8-slim AS build

WORKDIR /build

# Maven 镜像加速（阿里云）
COPY .m2/settings.xml /root/.m2/settings.xml

# 先复制 pom.xml，利用 Docker 缓存层加速重复构建
COPY pom.xml .
RUN mvn dependency:go-offline -B -q

# 复制源码并打包（跳过测试，加快构建速度）
COPY src ./src
RUN mvn package -DskipTests -B -q

# ---- Stage 2: 运行时镜像 ----
FROM openjdk:8-jre-slim

WORKDIR /app

# 设置时区
ENV TZ=Asia/Shanghai
RUN ln -snf /usr/share/zoneinfo/$TZ /etc/localtime && echo $TZ > /etc/timezone

# 从构建阶段复制 JAR
COPY --from=build /build/target/campus-errand-dispatch.jar app.jar

# 创建日志目录
RUN mkdir -p /app/logs

EXPOSE 9046

# JVM 参数可按需调整
ENTRYPOINT ["java", "-Xms256m", "-Xmx512m", "-jar", "app.jar"]
