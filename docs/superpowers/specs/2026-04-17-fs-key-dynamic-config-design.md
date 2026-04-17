# 设计文档：fs secret_key 动态化配置

日期：2026-04-17

## 背景

scm_filesystem 的 `secret_key` 当前在三处硬编码：
- `scm_backend` 各模块 `application-dev.yml`（3个文件）
- `scm_frontend` `.env.*`（3个文件）

且硬编码值与 `scm_filesystem` 数据库 `s_token` 表中的实际值不一致，导致上传接口 401 认证失败。

## 目标

- 消除硬编码，key 统一从 `scm_backend` 数据库 `s_app_config` 表读取
- 前端登录后从 session 动态获取 key，不依赖构建时环境变量
- 改动最小化，不引入新表

## 数据流

```
登录时：
scm_backend 读 s_app_config(code='SCM_FILESYSTEM')
→ 写入 UserSessionBo.appConfigBo
→ /api/v1/user/info 返回 user_session_bean（含 appConfigBo）
→ 前端 store 存储 fsSecretKey
→ fsRequest.js 从 store 动态读取

上传时（后端）：
BaseServiceImpl / AppBaseServiceImpl / WhAppBaseServiceImpl
→ isAppConfigService.getFsConfig()
→ Bearer token

上传时（前端）：
fsRequest.js → store.getters.fsSecretKey → Bearer token
```

## 数据库变更（scm_backend: scm_tenant_20250519_001）

```sql
ALTER TABLE s_app_config ADD COLUMN url varchar(256) NULL COMMENT '上传地址';

INSERT INTO s_app_config (code, app_key, secret_key, fs_config, name, short_name, url)
VALUES ('SCM_FILESYSTEM', NULL,
        'sk-15834ed9d5494a9cb6dffb4354c9e70ff3ceeabb54d14c0c8c9e3dba0a1e8986',
        '1', '文件系统', 'FS',
        'http://127.0.0.1:8089/fs/api/service/v1/upload');
```

`fs_config='1'` 作为标记区分 fs 配置记录。

## scm_backend 改动清单

### 1. 常量类新增
在合适的常量类（如 `SystemConstants`）中新增：
```java
public static final String APP_CODE_SCM_FILESYSTEM = "SCM_FILESYSTEM";
```

### 2. ISAppConfigService 新增方法
```java
SAppConfigEntity getFsConfig();
```

### 3. SAppConfigServiceImpl 实现
按 `code = SystemConstants.APP_CODE_SCM_FILESYSTEM` 查询返回。

### 4. SystemConfigProperies
删除 `fsUrl`、`secret_key` 字段及对应 getter/setter。

### 5. BaseServiceImpl / AppBaseServiceImpl / WhAppBaseServiceImpl
`uploadFile()` 中改为：
```java
SAppConfigEntity fsConfig = isAppConfigService.getFsConfig();
String uploadUrl = fsConfig.getUrl();
String secretKey = fsConfig.getSecret_key();
```

### 6. SystemBaseController
`uploadFile()` 和 `executeFileSystemDownloadUrlLogic()` 同样改为从 service 读取，删除对 `systemConfigProperies.getFsUrl()` 和 `getSecret_key()` 的调用。

### 7. resetUserSession()
构建 session 时调用 `isAppConfigService.getFsConfig()`，将结果转为 `SAppConfigBo` 写入 `userSessionBo.setAppConfigBo(...)`.

### 8. application-dev.yml（3处）
删除：
```yaml
fs-url: ...
secret_key: ...
fs-webclient-baseurl: ...
```

> 注：`s_app_config` 表需新增 `url varchar(256)` 列存储上传地址。

## scm_frontend 改动清单

### 1. store/modules/user.js
`getUserInfoAction` 中从 `user_session_bean.appConfigBo` 读取 `secret_key`，存入 state：
```js
state.fsSecretKey = user_session_bean.appConfigBo?.secret_key || ''
```

### 2. store/getters.js
新增：
```js
fsSecretKey: state => state.user.fsSecretKey
```

### 3. utils/fsRequest.js
request interceptor 改为：
```js
import store from '@/store'
config.headers['Authorization'] = 'Bearer ' + store.getters.fsSecretKey
```

### 4. .env.development / .env.staging / .env.test1
删除 `VITE_FILE_SYSTEM_SECRET_KEY` 行（`VITE_FILE_SYSTEM_UPLOAD_URL` 保留）。

## 不在本次范围内

- scm_filesystem 本身的 token 管理界面
- 多租户场景下每个租户独立 fs key（当前单 key 模式）
