# SCM 文件管理系统

基于 Spring Boot + React 的企业级文件管理系统，为 SCM 供应链管理平台提供统一的文件存储与管理服务。

![首页截图](docs/screenshot.png)

## 功能特性

- 文件上传、下载、预览
- 目录管理（创建、重命名、移动）
- 文件收藏与最近使用
- 文件分享（含访问控制）
- 回收站（软删除 + 永久删除）
- 存储增长趋势可视化
- 多存储后端支持（本地磁盘 / 阿里云 OSS 等）

## 技术栈

| 层级 | 技术 |
|------|------|
| 后端 | Spring Boot 3.5.5 · MyBatis-Plus · MySQL 8 · Redis |
| 前端 | React 19 · TypeScript · Tailwind CSS v4 · Recharts |
| 存储 | 本地磁盘（默认）· 阿里云 OSS · 七牛 · 腾讯 COS |

## 快速启动

```bash
# 后端（dev 环境，端口 8089）
mvn spring-boot:run -pl fs-start -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# 前端（进入 fs-web 目录）
cd fs-web
npm install
npm run dev
```

## 模块结构

```
fs-start            启动入口
fs-controller       Web UI 控制器
fs-api-controller   REST API 端点
fs-core             业务逻辑 + MyBatis 映射
fs-bean             实体 / VO / BO
fs-filemanager      存储抽象层
fs-security         Spring Security + OAuth2
fs-redis            Redis 缓存 + Session
fs-framework        基础类 · 数据源 · 异常处理
fs-web              React 前端
```

## 版本

v1.0.0
