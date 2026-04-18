# ---- Build Stage ----
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

# 安装 Node.js（fs-start pom.xml 的 exec-maven-plugin 会调用 npm）
RUN apk add --no-cache nodejs npm && \
    ln -s /usr/bin/npm /usr/local/bin/npm.cmd

# 先复制所有 pom.xml，利用 Docker 层缓存加速依赖下载
COPY pom.xml .
COPY fs-bean/pom.xml fs-bean/
COPY fs-common/pom.xml fs-common/
COPY fs-core/pom.xml fs-core/
COPY fs-api-controller/pom.xml fs-api-controller/
COPY fs-controller/pom.xml fs-controller/
COPY fs-filemanager/pom.xml fs-filemanager/
COPY fs-framework/pom.xml fs-framework/
COPY fs-security/pom.xml fs-security/
COPY fs-redis/pom.xml fs-redis/
COPY fs-excel/pom.xml fs-excel/
COPY fs-quartz/pom.xml fs-quartz/
COPY fs-start/pom.xml fs-start/

# 00autoCreateCode 目录在 pom.xml 中声明但不在仓库中，创建占位让 Maven 满足模块检查
RUN mkdir -p 00autoCreateCode && \
    printf '<project><modelVersion>4.0.0</modelVersion><parent><groupId>com.xinyirun</groupId><artifactId>fs-parent</artifactId><version>0.0.1-SNAPSHOT</version></parent><artifactId>00autoCreateCode</artifactId></project>' \
    > 00autoCreateCode/pom.xml

RUN mvn dependency:go-offline -pl fs-start -am -q

# 复制源码并构建
COPY . .
RUN mvn package -DskipTests -pl fs-start -am -q

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app

# 创建运行时目录
RUN mkdir -p /app/logs /app/chunks-temp /app/fs-data /app/temp_data /app/data /app/waitdelete

COPY --from=builder /build/fs-start/target/*.jar app.jar

EXPOSE 8089

ENTRYPOINT ["java", "-Dspring.profiles.active=docker", "-jar", "app.jar"]
