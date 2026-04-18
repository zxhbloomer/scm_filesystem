# Docker 本地一键部署实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 在 Windows 本地 Docker 环境中，一条 `docker compose up --build` 命令启动前后端服务，复用已有的 MySQL、Redis、MinIO 容器。

**Architecture:** 后端容器通过 `host.docker.internal`（Windows Docker Desktop 内置支持）访问宿主机上的 MySQL/Redis；前端容器用 nginx 托管静态文件并将 `/apis/` 反代到后端 `/fs/`；两个容器共享 bridge 网络 `fs-net`。存储后端通过数据库 `s_storage_setting` 表配置，使用 MinIO（AWS SDK v2，S3 兼容）。

**Tech Stack:** Docker Compose v2、Spring Boot 3.5.5 / Java 21、Maven 多模块、React 19 / nginx、MinIO S3

---

## 文件结构

```
docker/
├── docker-compose.yml              # 新建：一键启动入口
├── Dockerfile.backend              # 新建：后端多阶段构建
└── README.md                       # 新建：启动说明

fs-start/src/main/resources/
└── application-docker.yml          # 新建：docker profile 配置

fs-web/docker/
├── Dockerfile                      # 已有，不改
└── nginx.conf                      # 修改：proxy_pass 路径修正
```

---

### Task 1: 修正 nginx 反代路径

**背景：** 前端请求 `/apis/xxx`，后端 context-path 是 `/fs`。现有 nginx.conf 的 `proxy_pass` 没有做路径替换，会把 `/apis/xxx` 原样转发给后端，导致 404。需要改成 `proxy_pass http://fs-backend:8089/fs/`，nginx 会把 `/apis/` 前缀替换为 `/fs/`。

**Files:**
- Modify: `fs-web/docker/nginx.conf`

- [ ] **Step 1: 读取当前 nginx.conf**

```bash
cat fs-web/docker/nginx.conf
```

当前内容关键行：
```nginx
location /apis/ {
    proxy_pass ${API_BASE_URL};
```

- [ ] **Step 2: 修改 proxy_pass**

将 `fs-web/docker/nginx.conf` 中 `/apis/` location 的 `proxy_pass` 改为：

```nginx
    location /apis/ {
        proxy_pass ${API_BASE_URL}/fs/;
```

完整修改后的 nginx.conf：

```nginx
server {
    listen       80;
    server_name  _;

    root   /usr/share/nginx/html;
    index  index.html;

    # gzip
    gzip on;
    gzip_vary on;
    gzip_proxied any;
    gzip_comp_level 6;
    gzip_min_length 1000;
    gzip_types text/plain text/css text/xml application/json application/javascript application/xml+rss application/atom+xml image/svg+xml;

    # API reverse proxy — /apis/ → backend /fs/
    location /apis/ {
        proxy_pass ${API_BASE_URL}/fs/;
        proxy_set_header Host $host;
        proxy_set_header X-Real-IP $remote_addr;
        proxy_set_header X-Forwarded-For $proxy_add_x_forwarded_for;
        proxy_set_header X-Forwarded-Proto $scheme;

        # SSE support
        proxy_buffering off;
        proxy_cache off;
        proxy_read_timeout 86400s;

        # WebSocket support
        proxy_http_version 1.1;
        proxy_set_header Upgrade $http_upgrade;
        proxy_set_header Connection "upgrade";

        # upload size
        client_max_body_size 0;
    }

    # SPA fallback
    location / {
        try_files $uri $uri/ /index.html;
    }

    # static assets cache
    location ~* \.(js|css|png|jpg|jpeg|gif|ico|svg|woff|woff2|ttf|eot)$ {
        expires 30d;
        add_header Cache-Control "public, immutable";
    }
}
```

- [ ] **Step 3: 验证修改**

```bash
grep -n "proxy_pass" fs-web/docker/nginx.conf
```

预期输出：
```
        proxy_pass ${API_BASE_URL}/fs/;
```

---

### Task 2: 新建 application-docker.yml

**背景：** Spring Boot 通过 `SPRING_PROFILES_ACTIVE=docker` 加载 `application-docker.yml`。该文件必须放在 `fs-start/src/main/resources/` 下才能被打包进 classpath。主要改动：MySQL/Redis host 改为 `host.docker.internal`，日志和临时目录改为容器内路径，`save_storage_type` 保持 `LOCAL_DISK`（存储后端由数据库 `s_storage_setting` 表控制，不由此配置决定）。

**Files:**
- Create: `fs-start/src/main/resources/application-docker.yml`

- [ ] **Step 1: 创建文件**

创建 `fs-start/src/main/resources/application-docker.yml`，内容如下：

```yaml
#-----------------------tomcat设置---------------------------
server:
  port: 8089
  servlet:
    context-path: /fs
    session:
      cookie:
        name: FS_SESSION
      timeout: 1800
  tomcat:
    max-connections: 10000
    accept-count: 1000
    uri-encoding: UTF-8
    threads:
      max: 800
      min-spare: 30
    remoteip:
      remote-ip-header: x-forwarded-for
      protocol-header: x-forwarded-proto

storage:
  fsName: file
  save_storage_type: LOCAL_DISK
  backup_storage_type: NONE

#-----------------------spring 设置---------------------------
spring:
  devtools:
    restart:
      enabled: false
  data:
    redis:
      database: 14
      host: host.docker.internal
      commandtimeout: 3000
      timeout: 5000ms
      lettuce:
        pool:
          max-active: 8
          max-idle: 8
          max-wait: -1
          min-idle: 0
      password: ''
      port: 6379
  session:
    redis:
      flush-mode: ON_SAVE
      namespace: XINYIRUN_FS_SESSION_REDIS_KEY
    store-type: redis
  mvc:
    dispatch-options-request: true
    static-path-pattern: /static/**
  servlet:
    multipart:
      enabled: true
      max-file-size: 1024MB
      max-request-size: 1024MB
  datasource:
    dynamic:
      p6spy: false
      primary: master
      strict: false
      datasource:
        master:
          url: jdbc:mysql://host.docker.internal:3306/fs?tinyInt1isBit=true&useUnicode=true&characterEncoding=utf-8&autoReconnect=true&useSSL=false&allowPublicKeyRetrieval=true&serverTimezone=Asia/Shanghai&zeroDateTimeBehavior=convertToNull&rewriteBatchedStatements=true
          username: root
          password: 123456
          driver-class-name: com.mysql.cj.jdbc.Driver
          type: com.zaxxer.hikari.HikariDataSource
          hikari:
            minimum-idle: 5
            idle-timeout: 180000
            maximum-pool-size: 10
            auto-commit: true
            pool-name: FsHikariCP
            max-lifetime: 1800000
            connection-timeout: 30000
            connection-test-query: SELECT 1
  quartz:
    job-store-type: jdbc
    wait-for-jobs-to-complete-on-shutdown: true
    overwrite-existing-jobs: true
    jdbc:
      initialize-schema: never
    properties:
      org:
        quartz:
          scheduler:
            instanceName: FsScheduler
            instanceId: AUTO
          jobStore:
            class: org.springframework.scheduling.quartz.LocalDataSourceJobStore
            driverDelegateClass: org.quartz.impl.jdbcjobstore.StdJDBCDelegate
            useProperties: false
            tablePrefix: QRTZ_
            isClustered: true
            clusterCheckinInterval: 15000
            misfireThreshold: 12000
          threadPool:
            class: org.quartz.simpl.SimpleThreadPool
            threadCount: 20
            threadPriority: 5

#-----------------------RestTemplateConfiguration---------
RestTemplate-ConnectTimeout: 150000
RestTemplate-ReadTimeout: 150000

#-----------------------日志设置---------------------------
log:
  path: /app/logs
  logLevel: INFO

#-----------------------mybatis-plus 设置---------
mybatis-plus:
  configuration:
    jdbc-type-for-null: 'NULL'
    log-impl: org.apache.ibatis.logging.nologging.NoLoggingImpl
    map-underscore-to-camel-case: false
    call-setters-on-nulls: true
  global-config:
    db-config:
      id-type: AUTO
      insert-strategy: ALWAYS
      update-strategy: ALWAYS
  mapper-locations: 'classpath*:**/*Mapper.xml'
  type-handlers-package: com.xinyirun.fs.core.config.mybatis.typehandlers

#-----------------------fs Configuration---------
fs:
  config:
    log-print: false
    log-save-db: false
    sys-log: false
    operate-log: false
    operate-log-all: false
    simple-model: true
    redis-cache-expired-min: 30
  security:
    anon-resources-url: /,/index.html,/login,/s/**,/assets/**,/favicon.ico,/favicon.svg,/logo.svg,/svg/**,/fi/**,/css/**,/js/**,/fonts/**,/img/**,/api/v1/imagecode,/api/v1/sms/code,/api/v1/signup/mobile,/monitoring/**,/monitoring,/actuator/monitoring,/actuator/monitoring/**
    code:
      image:
        create-url: /api/v1/captcha/captchaImage
        expire-in: 60
        height: 36
        length: 4
        login-processing-url: /api/v1/user/token/get
        url:
        width: 148
        captcha-type: math
      sms:
        create-url: /api/v1/sms/code/check
        expire-in: 300
        length: 4
        login-processing-url: /mobile/login
        url: /api/v1/sms/code/check
        api-uri: http://222.73.117.158/msg/HttpBatchSendSM
        account: VIP-yrgyl8
        pswd: Tch922973
    create-new-session: false
    develop-model: true
    index-url: /index
    login-url: /login
    logout-url: /api/v1/logout
    remember-me-timeout: 3600
    session:
      maximum-sessions: 1
  url:
    base-url: http://localhost:8089/fs/files
    internal-base-url: http://localhost:8089/fs/files
    temp_dir: /app/temp_data
    temp_uri: temp_data
    apk_dir: /app/data/apk
    data_dir: /app/data
    delete_dir: /app/waitdelete
  chunk:
    temp-dir: /app/chunks-temp
  storage:
    data-dir: /app/fs-data
```

- [ ] **Step 2: 验证文件存在**

```bash
ls fs-start/src/main/resources/application-docker.yml
```

预期：文件存在，无报错。

---

### Task 3: 新建 Dockerfile.backend

**背景：** 多阶段构建，第一阶段用 Maven 编译，第二阶段只保留 JRE 和 jar，镜像更小。`-pl fs-start -am` 会自动构建 fs-start 的所有依赖模块。

**Files:**
- Create: `docker/Dockerfile.backend`

- [ ] **Step 1: 创建文件**

创建 `docker/Dockerfile.backend`，内容如下：

```dockerfile
# ---- Build Stage ----
FROM maven:3.9-eclipse-temurin-21-alpine AS builder
WORKDIR /build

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

RUN mvn dependency:go-offline -q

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

ENTRYPOINT ["java", "-jar", "app.jar"]
```

- [ ] **Step 2: 验证文件存在**

```bash
ls docker/Dockerfile.backend
```

---

### Task 4: 新建 docker-compose.yml

**背景：** 两个服务共享 `fs-net` 网络。Windows Docker Desktop 内置 `host.docker.internal` 解析，不需要 `extra_hosts`。volumes 挂载 logs 和 chunks-temp 保证数据持久化。

**Files:**
- Create: `docker/docker-compose.yml`

- [ ] **Step 1: 创建文件**

创建 `docker/docker-compose.yml`，内容如下：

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
    volumes:
      - ./logs:/app/logs
      - ./chunks-temp:/app/chunks-temp
      - ./fs-data:/app/fs-data
    networks:
      - fs-net
    restart: unless-stopped

  fs-frontend:
    build:
      context: ../fs-web
      dockerfile: docker/Dockerfile
      args:
        VITE_API_BASE_URL: ""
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

- [ ] **Step 2: 验证文件存在**

```bash
ls docker/docker-compose.yml
```

---

### Task 5: 新建 docker/README.md

**背景：** 记录前置步骤（创建 MinIO bucket）和启动命令，让任何人拿到项目都能一步跑起来。

**Files:**
- Create: `docker/README.md`

- [ ] **Step 1: 创建文件**

创建 `docker/README.md`，内容如下：

```markdown
# Docker 本地部署

## 前置条件

本地 Docker 中需已运行以下容器（端口默认）：

| 服务 | 容器名 | 端口 |
|------|--------|------|
| MySQL 8 | mysql8 | 3306 |
| Redis | redis | 6379 |
| MinIO | milvus-minio | 19000 (S3 API) |

## 首次启动前：创建 MinIO bucket

```bash
docker exec milvus-minio mc alias set local http://localhost:9000 minioadmin minioadmin
docker exec milvus-minio mc mb local/fs-bucket --ignore-existing
```

## 启动

在**项目根目录**下执行：

```bash
cd docker
docker compose up --build
```

首次构建需要下载 Maven 依赖和 npm 包，约需 5-15 分钟。

构建完成后访问：`http://localhost`

## 停止

```bash
docker compose down
```

## 数据目录

| 目录 | 用途 |
|------|------|
| `docker/logs/` | 后端日志 |
| `docker/chunks-temp/` | 分片上传临时文件 |
| `docker/fs-data/` | 本地存储文件（如使用本地存储） |

## 端口说明

| 端口 | 服务 |
|------|------|
| 80 | 前端（nginx） |
| 8089 | 后端（调试用） |

## 常见问题

**后端启动失败，日志显示 MySQL 连接拒绝**
确认 `mysql8` 容器正在运行：`docker ps | grep mysql8`

**后端启动失败，日志显示 Redis 连接拒绝**
确认 `redis` 容器正在运行：`docker ps | grep redis`

**上传文件失败，提示 NO_AVAILABLE_STORAGE**
需要在数据库 `s_storage_setting` 表中配置存储后端。
登录后进入「云存储配置」页面添加 MinIO 存储：
- endpoint: `http://host.docker.internal:19000`
- accessKey: `minioadmin`
- secretKey: `minioadmin`
- bucketName: `fs-bucket`
```

- [ ] **Step 2: 验证文件存在**

```bash
ls docker/README.md
```

---

### Task 6: 验证构建

**背景：** 确认所有文件就位后，执行一次完整构建验证没有编译错误。

- [ ] **Step 1: 确认文件清单**

```bash
ls docker/
ls fs-start/src/main/resources/application-docker.yml
grep "proxy_pass" fs-web/docker/nginx.conf
```

预期输出：
```
docker/:
Dockerfile.backend  README.md  docker-compose.yml

fs-start/src/main/resources/application-docker.yml

        proxy_pass ${API_BASE_URL}/fs/;
```

- [ ] **Step 2: 执行后端构建验证（可选，耗时较长）**

在项目根目录执行：

```bash
mvn package -DskipTests -pl fs-start -am -q
```

预期：`BUILD SUCCESS`，`fs-start/target/` 下生成 `*.jar`。

- [ ] **Step 3: 执行 docker compose 构建**

```bash
cd docker
docker compose build
```

预期：两个服务均显示 `Successfully built`，无报错。

- [ ] **Step 4: 启动并验证**

```bash
docker compose up -d
```

等待约 30 秒后：

```bash
# 检查容器状态
docker ps | grep -E "fs-backend|fs-frontend"

# 检查后端健康
curl -s -o /dev/null -w "%{http_code}" http://localhost:8089/fs/api/v1/captcha/captchaImage

# 检查前端
curl -s -o /dev/null -w "%{http_code}" http://localhost/
```

预期：
- 两个容器状态为 `Up`
- 后端返回 `200`
- 前端返回 `200`
