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
docker compose -f 30_docker-compose.yml up --build
```

首次构建需要下载 Maven 依赖和 npm 包，约需 5-15 分钟。

构建完成后访问：`http://localhost`

## 停止

```bash
docker compose -f 30_docker-compose.yml down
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
