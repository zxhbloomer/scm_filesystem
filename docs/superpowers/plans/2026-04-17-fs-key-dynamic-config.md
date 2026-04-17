# fs secret_key 动态化配置 实现计划

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 消除 scm_backend 和 scm_frontend 中 fs secret_key 的硬编码，改为从数据库 s_app_config 表动态读取，前端通过登录 session 获取。

**Architecture:** 在 scm_backend 的 s_app_config 表新增一条 code='SCM_FILESYSTEM' 的记录存储 url 和 secret_key；后端各上传入口从 ISAppConfigService.getFsConfig() 读取；登录时将 fs 配置写入 UserSessionBo.appConfigBo，前端从 session 动态获取 secret_key。

**Tech Stack:** Java 8 / Spring Boot / MyBatis-Plus / Vue 2 / Vuex

---

## 文件改动清单

### scm_backend
| 文件 | 操作 |
|------|------|
| `scm-common/.../constant/SystemConstants.java` | 修改：APP_CODE 内部类新增常量 |
| `scm-bean/.../entity/sys/config/config/SAppConfigEntity.java` | 修改：新增 url 字段 |
| `scm-bean/.../bo/sys/app/SAppConfigBo.java` | 修改：新增 url 字段 |
| `scm-core/.../service/sys/config/config/ISAppConfigService.java` | 修改：新增 getFsConfig() |
| `scm-core/.../serviceimpl/sys/config/config/SAppConfigServiceImpl.java` | 修改：实现 getFsConfig() |
| `scm-core/.../serviceimpl/base/v1/BaseServiceImpl.java` | 修改：uploadFile() 改用 getFsConfig() |
| `scm-core-app/.../serviceimpl/base/v1/AppBaseServiceImpl.java` | 修改：uploadFile() 改用 getFsConfig() |
| `scm-core-whapp/.../serviceimpl/base/v1/WhAppBaseServiceImpl.java` | 修改：uploadFile() 改用 getFsConfig() |
| `scm-framework/.../controller/system/v1/SystemBaseController.java` | 修改：uploadFile() + executeFileSystemDownloadUrlLogic() + resetUserSession() |
| `scm-framework/.../controller/app/v1/AppBaseController.java` | 修改：uploadFile() 改用 getFsConfig() |
| `scm-common/.../properies/SystemConfigProperies.java` | 修改：删除 fsUrl、secret_key、fsWebclientBaseurl |
| `scm-start/.../resources/application-dev.yml` | 修改：删除 fs-url、secret_key、fs-webclient-baseurl |
| `scm-start-parent/scm-bpm-start/.../application-dev.yml` | 修改：同上 |
| `scm-start-parent/scm-main-start/.../application-dev.yml` | 修改：同上 |

### scm_frontend
| 文件 | 操作 |
|------|------|
| `src/store/modules/user.js` | 修改：state 新增 fsSecretKey，mutation SET_FS_SECRET_KEY，getUserInfoAction 中提取并提交 |
| `src/store/getters.js` | 修改：新增 fsSecretKey getter |
| `src/utils/fsRequest.js` | 修改：从 store 动态读取 fsSecretKey |
| `src/.env.development` | 修改：删除 VITE_FILE_SYSTEM_SECRET_KEY |
| `src/.env.staging` | 修改：删除 VITE_FILE_SYSTEM_SECRET_KEY |
| `src/.env.test1` | 修改：删除 VITE_FILE_SYSTEM_SECRET_KEY |

---

## Task 1：数据库变更

**Files:**
- 数据库: `scm_tenant_20250519_001.s_app_config`

- [ ] **Step 1: 新增 url 列并插入 SCM_FILESYSTEM 记录**

```sql
ALTER TABLE s_app_config ADD COLUMN url varchar(256) NULL COMMENT '上传地址';

INSERT INTO s_app_config (code, app_key, secret_key, fs_config, name, short_name, url)
VALUES ('SCM_FILESYSTEM', NULL,
        'sk-15834ed9d5494a9cb6dffb4354c9e70ff3ceeabb54d14c0c8c9e3dba0a1e8986',
        '1', '文件系统', 'FS',
        'http://127.0.0.1:8089/fs/api/service/v1/upload');
```

执行命令：
```bash
docker exec mysql8 mysql -uroot -p123456 scm_tenant_20250519_001 -e "
ALTER TABLE s_app_config ADD COLUMN url varchar(256) NULL COMMENT '上传地址';
INSERT INTO s_app_config (code, app_key, secret_key, fs_config, name, short_name, url)
VALUES ('SCM_FILESYSTEM', NULL, 'sk-15834ed9d5494a9cb6dffb4354c9e70ff3ceeabb54d14c0c8c9e3dba0a1e8986', '1', '文件系统', 'FS', 'http://127.0.0.1:8089/fs/api/service/v1/upload');
"
```

- [ ] **Step 2: 验证**

```bash
docker exec mysql8 mysql -uroot -p123456 scm_tenant_20250519_001 -e "SELECT id, code, name, secret_key, url FROM s_app_config;"
```

期望输出包含 code=SCM_FILESYSTEM 的行，url 和 secret_key 均有值。

---

## Task 2：scm_backend — 常量 + Entity + Bo

**Files:**
- Modify: `scm-common/src/main/java/com/xinyirun/scm/common/constant/SystemConstants.java`
- Modify: `scm-bean/src/main/java/com/xinyirun/scm/bean/entity/sys/config/config/SAppConfigEntity.java`
- Modify: `scm-bean/src/main/java/com/xinyirun/scm/bean/system/bo/sys/app/SAppConfigBo.java`

- [ ] **Step 1: SystemConstants.APP_CODE 内部类新增常量**

找到文件中的 `APP_CODE` 内部类（当前有 WMS="00", ZT="10"），在末尾追加：

```java
/** 文件系统 */
public static final String SCM_FILESYSTEM = "SCM_FILESYSTEM";
```

完整 APP_CODE 类变为：
```java
public class APP_CODE {
    /** 云仓 */
    public static final String WMS = "00";
    /** 中台 */
    public static final String ZT = "10";
    /** 文件系统 */
    public static final String SCM_FILESYSTEM = "SCM_FILESYSTEM";
}
```

- [ ] **Step 2: SAppConfigEntity 新增 url 字段**

在 `fs_config` 字段声明之后新增：

```java
/**
 * 上传地址
 */
@TableField("url")
private String url;
```

- [ ] **Step 3: SAppConfigBo 新增 url 字段**

在 `fs_config` 字段声明之后新增：

```java
/**
 * 上传地址
 */
private String url;
```

---

## Task 3：scm_backend — ISAppConfigService + SAppConfigServiceImpl

**Files:**
- Modify: `scm-core/src/main/java/com/xinyirun/scm/core/system/service/sys/config/config/ISAppConfigService.java`
- Modify: `scm-core/src/main/java/com/xinyirun/scm/core/system/serviceimpl/sys/config/config/SAppConfigServiceImpl.java`

- [ ] **Step 1: ISAppConfigService 新增方法声明**

在接口末尾追加：

```java
/**
 * 获取文件系统配置
 */
SAppConfigEntity getFsConfig();
```

- [ ] **Step 2: SAppConfigServiceImpl 实现 getFsConfig()**

在 `getListData()` 方法之后追加：

```java
@Override
public SAppConfigEntity getFsConfig() {
    return mapper.getDataByCode(SystemConstants.APP_CODE.SCM_FILESYSTEM);
}
```

注意：需要在文件顶部确认已有 `import com.xinyirun.scm.common.constant.SystemConstants;`，若无则添加。

---

## Task 4：scm_backend — BaseServiceImpl / AppBaseServiceImpl / WhAppBaseServiceImpl

**Files:**
- Modify: `scm-core/src/main/java/com/xinyirun/scm/core/system/serviceimpl/base/v1/BaseServiceImpl.java`
- Modify: `scm-core-app/src/main/java/com/xinyirun/scm/core/app/serviceimpl/base/v1/AppBaseServiceImpl.java`
- Modify: `scm-core-whapp/src/main/java/com/xinyirun/scm/core/whapp/serviceimpl/base/v1/WhAppBaseServiceImpl.java`

- [ ] **Step 1: BaseServiceImpl — 注入 ISAppConfigService，修改 uploadFile()**

删除 `@Autowired private SystemConfigProperies systemConfigProperies;`

新增注入：
```java
@Autowired
private ISAppConfigService appConfigService;
```

修改 `uploadFile()` 方法中的两行：
```java
// 删除：
String uploadUrl = systemConfigProperies.getFsUrl();
// ...
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());

// 替换为：
com.xinyirun.scm.bean.entity.sys.config.config.SAppConfigEntity fsConfig = appConfigService.getFsConfig();
String uploadUrl = fsConfig.getUrl();
// ...
headers.set("Authorization", "Bearer " + fsConfig.getSecret_key());
```

新增 import（如未存在）：
```java
import com.xinyirun.scm.core.system.service.sys.config.config.ISAppConfigService;
```

- [ ] **Step 2: AppBaseServiceImpl — 同样修改**

删除 `@Autowired private SystemConfigProperies systemConfigProperies;`

新增：
```java
@Autowired
private ISAppConfigService appConfigService;
```

修改 `uploadFile()` 中：
```java
// 删除：
String uploadUrl = systemConfigProperies.getFsUrl();
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());

// 替换为：
com.xinyirun.scm.bean.entity.sys.config.config.SAppConfigEntity fsConfig = appConfigService.getFsConfig();
String uploadUrl = fsConfig.getUrl();
headers.set("Authorization", "Bearer " + fsConfig.getSecret_key());
```

新增 import：
```java
import com.xinyirun.scm.core.system.service.sys.config.config.ISAppConfigService;
```

- [ ] **Step 3: WhAppBaseServiceImpl — 同样修改**

与 AppBaseServiceImpl 完全相同的改法。

---

## Task 5：scm_backend — SystemBaseController

**Files:**
- Modify: `scm-framework/src/main/java/com/xinyirun/scm/framework/base/controller/system/v1/SystemBaseController.java`

- [ ] **Step 1: uploadFile() 改用 getFsConfig()**

找到 `uploadFile()` 方法，修改：
```java
// 删除：
String uploadFileUrl = systemConfigProperies.getFsUrl();
// ...
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());

// 替换为：
SAppConfigEntity fsConfig = isAppConfigService.getFsConfig();
String uploadFileUrl = fsConfig.getUrl();
// ...
headers.set("Authorization", "Bearer " + fsConfig.getSecret_key());
```

- [ ] **Step 2: executeFileSystemDownloadUrlLogic() 改用 getFsConfig()**

找到该方法，修改：
```java
// 删除：
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());

// 替换为：
SAppConfigEntity fsConfig = isAppConfigService.getFsConfig();
headers.set("Authorization", "Bearer " + fsConfig.getSecret_key());
```

- [ ] **Step 3: resetUserSession() 写入 appConfigBo**

在 `userSessionBo.setSys_Info(sysInfoBo);` 之后追加：

```java
// 设置 fs 配置
SAppConfigEntity fsConfigEntity = isAppConfigService.getFsConfig();
if (fsConfigEntity != null) {
    com.xinyirun.scm.bean.system.bo.sys.app.SAppConfigBo appConfigBo = new com.xinyirun.scm.bean.system.bo.sys.app.SAppConfigBo();
    appConfigBo.setCode(fsConfigEntity.getCode());
    appConfigBo.setSecret_key(fsConfigEntity.getSecret_key());
    appConfigBo.setUrl(fsConfigEntity.getUrl());
    appConfigBo.setName(fsConfigEntity.getName());
    userSessionBo.setAppConfigBo(appConfigBo);
}
```

- [ ] **Step 4: 删除 systemConfigProperies 对 fsUrl/secret_key 的引用**

确认 `systemConfigProperies` 在 SystemBaseController 中是否还有其他用途（如 `getDomainName()`、`getEnv()` 等）。若仍有其他字段被使用，保留注入但不再调用 `getFsUrl()` / `getSecret_key()`。

---

## Task 6：scm_backend — AppBaseController

**Files:**
- Modify: `scm-framework/src/main/java/com/xinyirun/scm/framework/base/controller/app/v1/AppBaseController.java`

- [ ] **Step 1: 注入 ISAppConfigService**

AppBaseController 当前没有 ISAppConfigService，需要新增注入：

```java
@Autowired
private ISAppConfigService isAppConfigService;
```

新增 import：
```java
import com.xinyirun.scm.core.system.service.sys.config.config.ISAppConfigService;
import com.xinyirun.scm.bean.entity.sys.config.config.SAppConfigEntity;
```

- [ ] **Step 2: uploadFile() 改用 getFsConfig()**

```java
// 删除：
String uploadFileUrl = systemConfigProperies.getFsUrl();
// ...
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());

// 替换为：
SAppConfigEntity fsConfig = isAppConfigService.getFsConfig();
String uploadFileUrl = fsConfig.getUrl();
// ...
headers.set("Authorization", "Bearer " + fsConfig.getSecret_key());
```

- [ ] **Step 3: 检查 systemConfigProperies 在 AppBaseController 中的其他用途**

若 `systemConfigProperies` 仅用于 fsUrl/secret_key，则删除注入；若还有其他字段使用，保留注入。

---

## Task 7：scm_backend — SystemConfigProperies + application-dev.yml

**Files:**
- Modify: `scm-common/src/main/java/com/xinyirun/scm/common/properies/SystemConfigProperies.java`
- Modify: `scm-start/src/main/resources/application-dev.yml`
- Modify: `scm-start-parent/scm-bpm-start/src/main/resources/application-dev.yml`
- Modify: `scm-start-parent/scm-main-start/src/main/resources/application-dev.yml`

- [ ] **Step 1: SystemConfigProperies 删除 fsUrl、secret_key、fsWebclientBaseurl**

删除以下字段及其 getter/setter：
- `private String fsUrl;` 及 `getFsUrl()` / `setFsUrl()`
- `private String secret_key;` 及 `getSecret_key()` / `setSecret_key()`
- `private String fsWebclientBaseurl;` 及 `getFsWebclientBaseurl()` / `setFsWebclientBaseurl()`

- [ ] **Step 2: 三处 application-dev.yml 删除对应配置项**

每个文件中删除：
```yaml
fs-url: ...
secret_key: ...
fs-webclient-baseurl: ...
```

具体位置：
- `scm-start/src/main/resources/application-dev.yml` 第 456-459 行附近
- `scm-start-parent/scm-bpm-start/src/main/resources/application-dev.yml` 第 282-285 行附近
- `scm-start-parent/scm-main-start/src/main/resources/application-dev.yml` 第 350-353 行附近

---

## Task 8：scm_frontend — store/modules/user.js

**Files:**
- Modify: `src/store/modules/user.js`

- [ ] **Step 1: state 新增 fsSecretKey**

在 `state` 对象中追加：
```js
fsSecretKey: ''
```

- [ ] **Step 2: mutations 新增 SET_FS_SECRET_KEY**

在 mutations 对象中追加：
```js
SET_FS_SECRET_KEY: (state, fsSecretKey) => {
  state.fsSecretKey = fsSecretKey
}
```

- [ ] **Step 3: getUserInfoAction 中提取并提交 fsSecretKey**

在 `commit('SET_SESSION_BEAN', user_session_bean)` 之后追加：

```js
// 提取 fs secret_key
if (user_session_bean && user_session_bean.appConfigBo && user_session_bean.appConfigBo.secret_key) {
  commit('SET_FS_SECRET_KEY', user_session_bean.appConfigBo.secret_key)
}
```

---

## Task 9：scm_frontend — getters.js + fsRequest.js + .env 文件

**Files:**
- Modify: `src/store/getters.js`
- Modify: `src/utils/fsRequest.js`
- Modify: `.env.development`
- Modify: `.env.staging`
- Modify: `.env.test1`

- [ ] **Step 1: getters.js 新增 fsSecretKey**

在 `userSessionBean` getter 之后追加：
```js
fsSecretKey: state => state.user.fsSecretKey,
```

- [ ] **Step 2: fsRequest.js 改为从 store 动态读取**

在文件顶部 `import axios from 'axios'` 之后追加：
```js
import store from '@/store'
```

修改 request interceptor 中的 Authorization 行：
```js
// 删除：
config.headers['Authorization'] = 'Bearer ' + import.meta.env.VITE_FILE_SYSTEM_SECRET_KEY

// 替换为：
config.headers['Authorization'] = 'Bearer ' + store.getters.fsSecretKey
```

- [ ] **Step 3: 三个 .env 文件删除 VITE_FILE_SYSTEM_SECRET_KEY**

`.env.development`、`.env.staging`、`.env.test1` 各删除：
```
VITE_FILE_SYSTEM_SECRET_KEY = '1d7ee618-2fcb-5ec3-b0b2-d6df9115301d'
```

保留 `VITE_FILE_SYSTEM_UPLOAD_URL = '/fs'`（这是代理路径，不是 key）。

---

## 验证步骤

- [ ] **验证 1：scm_backend 编译**
```bash
cd D:/2025_project/20_project_in_github/00_scm_backend/scm_backend
mvn clean install -DskipTests
```
期望：BUILD SUCCESS

- [ ] **验证 2：登录后 session 包含 appConfigBo**

启动 scm_backend，登录后调用 `/api/v1/user/info`，确认响应中 `data.user_session_bean.appConfigBo.secret_key` 有值。

- [ ] **验证 3：前端上传功能**

启动 scm_frontend，登录后尝试上传文件，确认请求头 `Authorization: Bearer sk-15834ed9...` 正确，上传成功返回 200。
