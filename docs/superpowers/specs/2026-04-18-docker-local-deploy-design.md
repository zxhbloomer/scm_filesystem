# Docker 本地一键部署设计文档

> **For agentic workers:** 本文档是设计 spec，实现请参考对应 plan 文件。

**Goal:** 在 Windows 本地 Docker 环境中，一条 `docker compose up` 命令启动前后端服务，复用已有的 MySQL、Redis、MinIO 容器。

**Architecture:** 后端容器通过 `host.docker.internal` 访问宿主机上已运行的 MySQL/Redis/MinIO；前端容器用 nginx 托管静态文件并反代 `/apis/` 到后端；两个容器共享自定义 bridge 网络 `fs-net`。

**Tech Stack:** Docker Compose v2、Spring Boot 3.5.5 / Java 21、React 19 / nginx、MinIO（S3 兼容）

---

## 现有基础设施（复用，不新建）

| 服务 | 容器名 | 宿主机端口 | 凭证 |
|------|--------|-----------|------|
| MySQL 8 | `mysql8` | 3306 | root / 123456，库名 `fs` |
| Redis | `redis` | 6379 | 无密码 |
| MinIO | `milvus-minio` | 19000 (S3 API) | minioadmin / minioadmin |

三个容器各自在独立 Docker 网络，通过宿主机端口暴露。后端容器用 `host.docker.internal` 访问。

---

## 文件结构

```
docker/
├── docker-compose.yml          # 一键启动入口（从项目根目录执行）
├── Dockerfile.backend          # 后端多阶段构建
├── application-docker.yml      # Spring Boot docker profile
└── README.md                   # 启动说明
```

`fs-web/docker/Dockerfile` 和 `fs-web/docker/nginx.conf` 已存在，直接复用。

---

## docker-compose.yml 设计

```yaml
services:
  fs-backend:
    build:
      context: ..
      dockerfile: docker/Dockerfile.backend
    container_name: fs-backend
    ports:
      - "8089:8089"
    environment:
      - SPRING_PROFILES_ACTIVE=docker
    extra_hosts:
      - "host.docker.internal:host-gateway"
    networks:
      - fs-net
    restart: unless-stopped

  fs-frontend:
    build:
      context: ../fs-web
      dockerfile: docker/Dockerfile
      args:
        - VITE_API_BASE_URL=
    container_name: fs-frontend
    ports:
      - "80:80"
    environment:
      - API_BASE_URL=http://fs-backend:8089
    depends_on:
      - fs-backend
    networks:
      - fs-net
    restart: unless-stopped

networks:
  fs-net:
    driver: bridge
```

**关键设计决策：**
- `VITE_API_BASE_URL` 构建时为空，前端用相对路径 `/apis/`，由 nginx 代理到 `fs-backend:8089`
- `API_BASE_URL=http://fs-backend:8089` 是 nginx 运行时变量，两个容器在同一 `fs-net` 网络内直接通信
- `extra_hosts: host.docker.internal:host-gateway` 让后端容器能访问宿主机的 MySQL/Redis/MinIO

---

## Dockerfile.backend

```dockerfile
# ---- Build Stage ----
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build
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
RUN mvn dependency:go-offline -q
COPY . .
RUN mvn package -DskipTests -pl fs-start -am -q

# ---- Runtime Stage ----
FROM eclipse-temurin:21-jre-alpine
WORKDIR /app
COPY --from=builder /build/fs-start/target/*.jar app.jar
EXPOSE 8089
ENTRYPOINT ["java", "-jar", "app.jar"]
```

---

## application-docker.yml

放在 `docker/application-docker.yml`，构建时复制到 `fs-start/src/main/resources/`，或通过 volume 挂载到容器内 `/app/config/`（Spring Boot 自动加载外部 config 目录）。

**推荐方案：构建时复制**，避免运行时挂载路径问题。

关键配置变更：

| 配置项 | dev 值 | docker 值 |
|--------|--------|-----------|
| MySQL host | `127.0.0.1` | `host.docker.internal` |
| Redis host | `127.0.0.1` | `host.docker.internal` |
| 存储类型 `save_storage_type` | `LOCAL_DISK` | `ALI_OSS`（指向 MinIO） |
| MinIO endpoint | 无 | `http://host.docker.internal:19000` |
| MinIO accessKey | 无 | `minioadmin` |
| MinIO secretKey | 无 | `minioadmin` |
| MinIO bucket | 无 | `fs-bucket` |
| 文件访问 base-url | `localhost:8089/fs/files` | `localhost:8089/fs/files` |
| 日志路径 | `D:/spring_log/fs/` | `/app/logs` |
| 分片临时目录 | `D:/fs-chunks-temp` | `/app/chunks-temp` |

---

## MinIO bucket 初始化

启动前需要在 MinIO 中创建 `fs-bucket`。通过 `mc` 命令完成：

```bash
docker exec milvus-minio mc alias set local http://localhost:9000 minioadmin minioadmin
docker exec milvus-minio mc mb local/fs-bucket --ignore-existing
docker exec milvus-minio mc anonymous set download local/fs-bucket
```

这一步写入 `docker/README.md` 的前置步骤中。

---

## 启动流程

```bash
# 1. 创建 MinIO bucket（首次）
docker exec milvus-minio mc alias set local http://localhost:9000 minioadmin minioadmin
docker exec milvus-minio mc mb local/fs-bucket --ignore-existing

# 2. 一键启动
cd docker
docker compose up --build
```

访问 `http://localhost` 即可。

---

## 端口占用说明

| 端口 | 用途 |
|------|------|
| 80 | 前端（nginx） |
| 8089 | 后端（仅调试用，正常通过前端 nginx 访问） |
