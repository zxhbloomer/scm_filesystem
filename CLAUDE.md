# CLAUDE.md

This file provides guidance to Claude Code (claude.ai/code) when working with code in this repository.

## Build & Run

```bash
# Build all modules
mvn clean install

# Build without tests
mvn clean install -DskipTests

# Run the application (dev profile)
mvn spring-boot:run -pl fs-start -Dspring-boot.run.arguments="--spring.profiles.active=dev"

# Run tests
mvn test

# Run tests for a specific module
mvn test -pl fs-core
```

The application starts on port `8089` with context path `/fs`.

## Module Architecture

This is a Spring Boot 2.4.3 / Java 1.8 Maven multi-module project. Dependency flow:

```
fs-start (entry point, MapperScan, main class)
  ├── fs-controller       (web UI controllers)
  ├── fs-api-controller   (REST API endpoints)
  ├── fs-filemanager      (storage abstraction layer)
  ├── fs-security         (Spring Security + OAuth2)
  ├── fs-redis            (Redis caching + session)
  ├── fs-framework        (base classes, datasource, exception handlers, CORS)
  ├── fs-excel            (Apache POI / EasyExcel import/export)
  └── fs-core             (business logic, MyBatis Plus mappers)
        ├── fs-bean       (entities, DTOs, AOs, BOs)
        └── fs-quartz     (Quartz scheduler jobs + mappers)
```

`fs-common` is a shared dependency used across all modules (utilities, constants, enums, config properties).

## Key Architectural Points

**Storage abstraction** (`fs-filemanager`): The `StorageProperties` class configures the active backend. Supported backends: `LOCAL_DISK`, `ALI_OSS` (Aliyun), Qiniu, Tencent COS, HDFS, SSH/SFTP. Primary storage defaults to `LOCAL_DISK`; backup defaults to `ALI_OSS`.

**MyBatis Plus mappers** are scanned from two packages declared in `FsServerStart`:
- `com.xinyirun.fs.core.system.mapper`
- `com.xinyirun.fs.quartz.mapper`

**Entity scanning** is also declared in `FsServerStart` — new entity packages must be registered there.

**Profiles**: `dev`, `centos-dev`, `prod`, `dlprod`, `zlprod`. Active profile is set in `application.yml` (`spring.profiles.active=dev`). Dev runs on MySQL 8.0.23 with Druid connection pool and Redis on `127.0.0.1:6379` (DB 13).

**Session**: Spring Session backed by Redis, namespace `XINYIRUN_FS_SESSION_REDIS_KEY`, timeout 1800s.

**API docs**: Swagger/SpringFox 3.0.0 — available at `/fs/swagger-ui/` when running.

## Code Generation

`00autoCreateCode` module contains utilities for generating boilerplate (mappers, services, controllers). Use it when adding new entities rather than writing CRUD scaffolding by hand.
