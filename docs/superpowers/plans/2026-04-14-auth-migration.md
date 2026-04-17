# Auth Migration: app_key+secret_key → Bearer Token Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Replace legacy dual-key POST param auth with Authorization: Bearer header across scm_filesystem, scm_frontend, and scm_backend.

**Architecture:** Delete 6 legacy files in scm_filesystem, extend the existing Bearer Token filter chain (Order 2) to also cover /api/service/**, add a new FsServiceUploadController + FsUploadServiceImpl that returns UploadFileResultAo with url/internal_url. Update scm_frontend fsRequest.js interceptor and 10 components. Update scm_backend 5 uploadFile() methods.

**Tech Stack:** Spring Boot 3, Spring Security 6, MyBatis Plus, MinIO SDK, Aliyun OSS SDK, Vue 3, Axios

---

## Phase 1: scm_filesystem — Delete Legacy + Fix Security Config

### Task 1: Delete legacy files

**Files:**
- Delete: `fs-security/src/main/java/com/xinyirun/fs/security/token/api/TokenAuthenticationFilter.java`
- Delete: `fs-core/src/main/java/com/xinyirun/fs/core/service/sys/app/token/ISTokenService.java`
- Delete: `fs-core/src/main/java/com/xinyirun/fs/core/serviceimpl/sys/app/token/STokenServiceImpl.java`
- Delete: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileUploadDownloadApiController.java`
- Delete: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileExportApiController.java`
- Delete: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileBackupApiController.java`

- [ ] **Step 1: Delete the 6 legacy files**

```bash
rm fs-security/src/main/java/com/xinyirun/fs/security/token/api/TokenAuthenticationFilter.java
rm fs-core/src/main/java/com/xinyirun/fs/core/service/sys/app/token/ISTokenService.java
rm fs-core/src/main/java/com/xinyirun/fs/core/serviceimpl/sys/app/token/STokenServiceImpl.java
rm fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileUploadDownloadApiController.java
rm fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileExportApiController.java
rm fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/FileBackupApiController.java
```

---

### Task 2: Fix FsSecurityConfig — remove Order 4, extend Order 2, clean dead imports

**Files:**
- Modify: `fs-security/src/main/java/com/xinyirun/fs/security/config/FsSecurityConfig.java`

- [ ] **Step 1: Remove dead imports and ISTokenService field**

Remove these 4 import lines (currently lines 6, 18, 19, 20):
```java
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.security.token.api.ResultExceptionTranslationFilter;
import com.xinyirun.fs.security.token.api.TokenAuthenticationFilter;
import com.xinyirun.fs.security.token.api.TokenAuthenticationProvider;
```

Remove the field (around line 76):
```java
@Autowired
private ISTokenService tokenService;
```

- [ ] **Step 2: Extend Order 2 openApiFilterChain to cover /api/service/**

Replace the existing `openApiFilterChain` method. Change `.securityMatcher("/api/open/**")` to match both paths:

```java
@Bean
@Order(2)
public SecurityFilterChain openApiFilterChain(HttpSecurity http) throws Exception {
    BearerTokenAuthenticationProvider bearerProvider =
        new BearerTokenAuthenticationProvider(tokenManageService);
    AuthenticationManager authManager = new ProviderManager(List.of(bearerProvider));

    http
        .securityMatcher("/api/open/**", "/api/service/**")
        .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
        .addFilterBefore(new BearerTokenAuthenticationFilter(authManager), BasicAuthenticationFilter.class)
        .authenticationManager(authManager)
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    return http.build();
}
```

- [ ] **Step 3: Delete the entire Order 4 apiTokenFilterChain method**

Remove the entire method (currently lines ~248-268):
```java
@Bean
@Order(4)
public SecurityFilterChain apiTokenFilterChain(HttpSecurity http) throws Exception {
    // ... entire method body — DELETE ALL OF IT
}
```

---

### Task 3: Remove ISTokenService from SDiskfileServiceImpl

**Files:**
- Modify: `fs-core/src/main/java/com/xinyirun/fs/core/serviceimpl/fs/SDiskfileServiceImpl.java`

- [ ] **Step 1: Remove import (line 26) and field (lines 51-52)**

```java
// REMOVE import:
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;

// REMOVE field:
@Autowired
ISTokenService iSTokenService;
```

---

### Task 4: Add fs-filemanager dependency to fs-core/pom.xml

**Files:**
- Modify: `fs-core/pom.xml`

- [ ] **Step 1: Add dependency inside `<dependencies>` block**

```xml
<dependency>
    <groupId>com.xinyirun.fs</groupId>
    <artifactId>fs-filemanager</artifactId>
</dependency>
```

---

### Task 5: Add @JSONField alias to UploadFileResultAo

**Files:**
- Modify: `fs-bean/src/main/java/com/xinyirun/fs/bean/ao/filesystem/UploadFileResultAo.java`

- [ ] **Step 1: Add @JSONField alias to fileUuid field (around line 21)**

Add import if not present:
```java
import com.alibaba.fastjson2.annotation.JSONField;
```

Annotate the field:
```java
@JSONField(name = "fileId")
private String fileUuid;
```

---

## Phase 2: scm_filesystem — New Upload Service + Controller

### Task 6: Create IFsUploadService interface

**Files:**
- Create: `fs-core/src/main/java/com/xinyirun/fs/core/service/fs/IFsUploadService.java`

- [ ] **Step 1: Create the interface**

```java
package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.springframework.web.multipart.MultipartFile;

public interface IFsUploadService {
    UploadFileResultAo upload(MultipartFile file, STokenVo token, String path);
}
```

---

### Task 7: Create FsUploadServiceImpl

**Files:**
- Create: `fs-core/src/main/java/com/xinyirun/fs/core/serviceimpl/fs/FsUploadServiceImpl.java`

- [ ] **Step 1: Create the service**

```java
package com.xinyirun.fs.core.serviceimpl.fs;

import com.fasterxml.jackson.core.type.TypeReference;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.common.exception.ApiBusinessException;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.service.fs.IFsUploadService;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.filemanager.impl.open.MinioStorageUploader;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.stereotype.Service;
import org.springframework.web.multipart.MultipartFile;

import java.math.BigDecimal;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;
import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.Map;
import java.util.UUID;

@Service
@Slf4j
public class FsUploadServiceImpl implements IFsUploadService {

    @Autowired
    private ISTokenManageService tokenManageService;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @Autowired
    private ObjectMapper objectMapper;

    @Value("${fs.storage.data-dir:${java.io.tmpdir}/fs-data}")
    private String storageDataDir;

    @Value("${fs.url.base-url:http://localhost:8089/fs/files}")
    private String fsBaseUrl;

    @Value("${fs.url.internal-base-url:http://localhost:8089/fs/files}")
    private String fsInternalUrl;

    @Override
    public UploadFileResultAo upload(MultipartFile file, STokenVo token, String path) {
        SStorageSettingVo storageSetting = tokenManageService.selectStorage(token);
        if (storageSetting == null) {
            throw new ApiBusinessException(ApiResultEnum.NO_AVAILABLE_STORAGE);
        }

        String originalName = file.getOriginalFilename();
        String fileId = UUID.randomUUID().toString().replace("-", "");
        String suffix = "";
        if (originalName != null && originalName.contains(".")) {
            suffix = originalName.substring(originalName.lastIndexOf(".") + 1);
        }
        String storedFileName = fileId + (suffix.isEmpty() ? "" : "." + suffix);
        String datePath = LocalDate.now().toString().replace("-", "/");
        String objectKey = datePath + "/" + storedFileName;

        String platformIdentifier = storageSetting.getPlatform_identifier();
        String url;
        String internalUrl;

        try {
            Map<String, Object> cfg = null;
            if (storageSetting.getConfig_data() != null && !storageSetting.getConfig_data().isEmpty()) {
                cfg = objectMapper.readValue(storageSetting.getConfig_data(),
                        new TypeReference<Map<String, Object>>() {});
            }

            if ("minio".equals(platformIdentifier)) {
                String endpoint   = (String) cfg.get("endpoint");
                String accessKey  = (String) cfg.get("accessKey");
                String secretKey  = (String) cfg.get("secretKey");
                String bucketName = (String) cfg.get("bucketName");
                MinioStorageUploader uploader = new MinioStorageUploader(endpoint, accessKey, secretKey, bucketName);
                try {
                    uploader.upload(file, objectKey);
                } finally {
                    uploader.close();
                }
                String publicEndpoint = (cfg.containsKey("publicEndpoint") && cfg.get("publicEndpoint") != null
                        && !cfg.get("publicEndpoint").toString().isEmpty())
                        ? cfg.get("publicEndpoint").toString() : endpoint;
                url         = publicEndpoint + "/" + bucketName + "/" + objectKey;
                internalUrl = endpoint + "/" + bucketName + "/" + objectKey;

            } else if ("aliyun_oss".equals(platformIdentifier)) {
                String endpoint   = (String) cfg.get("endpoint");
                String accessKey  = (String) cfg.get("accessKey");
                String secretKey  = (String) cfg.get("secretKey");
                String bucketName = (String) cfg.get("bucketName");
                String customDomain = (String) cfg.get("customDomain");
                com.aliyun.oss.OSS ossClient = new com.aliyun.oss.OSSClientBuilder()
                        .build(endpoint, accessKey, secretKey);
                try {
                    ossClient.putObject(bucketName, objectKey, file.getInputStream());
                } finally {
                    ossClient.shutdown();
                }
                if (customDomain != null && !customDomain.isEmpty()) {
                    url = "https://" + customDomain + "/" + objectKey;
                } else {
                    url = "https://" + bucketName + "." + endpoint + "/" + objectKey;
                }
                internalUrl = url;

            } else {
                // local storage — objectKey is relative: datePath/storedFileName
                Path storageDir = Paths.get(storageDataDir, datePath);
                Path finalFile = storageDir.resolve(storedFileName);
                Files.createDirectories(storageDir);
                file.transferTo(finalFile.toFile());
                url         = fsBaseUrl + "/" + objectKey;
                internalUrl = fsInternalUrl + "/" + objectKey;
            }
        } catch (ApiBusinessException e) {
            throw e;
        } catch (Exception e) {
            log.error("FsUploadServiceImpl: upload failed, platform={}", platformIdentifier, e);
            throw new ApiBusinessException(ApiResultEnum.UNKONW_ERROR);
        }

        SDiskfileEntity diskfile = new SDiskfileEntity();
        diskfile.setFileid(fileId);
        diskfile.setObject_key(objectKey);
        diskfile.setFile_name(originalName);
        diskfile.setDisplay_name(originalName);
        diskfile.setOriginal_name(originalName);
        diskfile.setFile_ext(suffix);
        diskfile.setFile_size(BigDecimal.valueOf(file.getSize()));
        diskfile.setUser_id(token.getOwner_user_id());
        diskfile.setStorage_platform_setting_id(storageSetting.getId());
        diskfile.setIs_dir(false);
        diskfile.setIs_deleted(false);
        diskfile.setUpload_date(LocalDateTime.now());
        diskfileMapper.insert(diskfile);

        UploadFileResultAo result = new UploadFileResultAo();
        result.setFileUuid(fileId);
        result.setFileName(originalName);
        result.setFile_size(file.getSize());
        result.setUrl(url);
        result.setInternal_url(internalUrl);
        return result;
    }
}
```

---

### Task 8: Create FsServiceUploadController

**Files:**
- Create: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/fs/FsServiceUploadController.java`

- [ ] **Step 1: Create the controller**

```java
package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.core.service.fs.IFsUploadService;
import com.xinyirun.fs.security.token.open.BearerTokenAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/service/v1")
@Tag(name = "服务端上传接口（Bearer Token）")
public class FsServiceUploadController {

    @Autowired
    private IFsUploadService uploadService;

    @Operation(summary = "外部系统上传文件（Bearer Token 认证，兼容旧 /api/service/v1/upload 路径）")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiJsonResultAo<UploadFileResultAo>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path,
            HttpServletRequest request) {
        BearerTokenAuthentication auth =
            (BearerTokenAuthentication) SecurityContextHolder.getContext().getAuthentication();
        STokenVo token = (STokenVo) auth.getPrincipal();
        UploadFileResultAo result = uploadService.upload(file, token, path);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result));
    }
}
```

---

### Task 9: Refactor FsOpenUploadController to delegate to FsUploadServiceImpl

**Files:**
- Modify: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/fs/FsOpenUploadController.java`

- [ ] **Step 1: Replace entire class body with thin delegation**

```java
package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.ao.filesystem.UploadFileResultAo;
import com.xinyirun.fs.bean.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.bean.result.utils.v1.ApiResultUtil;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.core.service.fs.IFsUploadService;
import com.xinyirun.fs.security.token.open.BearerTokenAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

@RestController
@RequestMapping("/api/open")
@Tag(name = "开放上传接口")
public class FsOpenUploadController {

    @Autowired
    private IFsUploadService uploadService;

    @Operation(summary = "外部系统上传文件（Bearer Token 认证）")
    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiJsonResultAo<UploadFileResultAo>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path,
            HttpServletRequest request) {
        BearerTokenAuthentication auth =
            (BearerTokenAuthentication) SecurityContextHolder.getContext().getAuthentication();
        STokenVo token = (STokenVo) auth.getPrincipal();
        UploadFileResultAo result = uploadService.upload(file, token, path);
        return ResponseEntity.ok().body(ApiResultUtil.OK(result));
    }
}
```

---

### Task 10: Add fs.url config to application-dev.yml

**Files:**
- Modify: `fs-start/src/main/resources/application-dev.yml`

- [ ] **Step 1: Add url config block under `fs:` section**

```yaml
fs:
  url:
    base-url: http://localhost:8089/fs/files
    internal-base-url: http://localhost:8089/fs/files
```

---

## Phase 3: scm_frontend — Add Bearer Token Header, Remove Credential Params

### Task 11: Add Bearer Token interceptor to fsRequest.js

**Files:**
- Modify: `src/utils/fsRequest.js` (in scm_frontend repo)

- [ ] **Step 1: Add request interceptor after axios instance creation**

```js
service.interceptors.request.use(config => {
  config.headers['Authorization'] = 'Bearer ' + import.meta.env.VITE_FILE_SYSTEM_SECRET_KEY
  return config
})
```

---

### Task 12: Remove VITE_FILE_SYSTEM_APP_KEY from .env files

**Files:**
- Modify: `.env.development`
- Modify: `.env.staging`
- Modify: `.env.test1`

- [ ] **Step 1: Delete the app_key line from all three files**

In each file, remove:
```
VITE_FILE_SYSTEM_APP_KEY=...
```

`VITE_FILE_SYSTEM_SECRET_KEY` stays unchanged.

---

### Task 13: Remove credential params from 10 component files

**Files:**
- Modify: `src/components/10_file/SimpleUpload/index.vue`
- Modify: `src/components/10_file/SimpleUploadMutilFile/index.vue`
- Modify: `src/components/10_file/SimpleApkUpload/index.vue`
- Modify: `src/components/50_preview_card/preview_card_new.vue`
- Modify: `src/components/50_preview_card/preview_card_zl.vue`
- Modify: `src/components/50_preview_card/preview_card_video_zl.vue`
- Modify: `src/components/CropPicture/cropPrcture.vue`
- Modify: `src/components/markdown/editor.vue`
- Modify: `src/views/20_master/user/userAvatar.vue`
- Modify: `src/components/70_ai/components/chat/input/ChatInputWrap.vue`

- [ ] **Step 1: Query-string pattern (SimpleUpload, SimpleUploadMutilFile, ChatInputWrap)**

Strip credential query params from upload action URL:
```js
// BEFORE:
action: fsUrl + '/api/service/v1/upload?app_key=' + appKey + '&secret_key=' + secretKey
// AFTER:
action: fsUrl + '/api/service/v1/upload'
```

- [ ] **Step 2: FormData pattern (SimpleApkUpload, preview_card_*, cropPrcture, editor, userAvatar)**

Remove the two credential append lines:
```js
// REMOVE:
param.append('app_key', import.meta.env.VITE_FILE_SYSTEM_APP_KEY)
param.append('secret_key', import.meta.env.VITE_FILE_SYSTEM_SECRET_KEY)
```

Authorization header is now injected automatically by the fsRequest.js interceptor (Task 11).

---

## Phase 4: scm_backend — Add Bearer Token Header, Remove Credential Params

### Task 14: Update SystemBaseController.uploadFile() and remove getFileSystemUrl()

**Files:**
- Modify: search for `SystemBaseController.java` in scm_backend

- [ ] **Step 1: Replace credential params with Authorization header in uploadFile()**

```java
// REMOVE:
param.add("app_key", systemConfigProperies.getApp_key());
param.add("secret_key", systemConfigProperies.getSecret_key());

// ADD to HttpHeaders:
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());
```

- [ ] **Step 2: Check callers of getFileSystemUrl() then delete it**

```bash
grep -rn "getFileSystemUrl" --include="*.java" .
```

If no callers found: delete the entire `getFileSystemUrl()` method.

---

### Task 15: Update AppBaseController.uploadFile()

**Files:**
- Modify: search for `AppBaseController.java` in scm_backend

- [ ] **Step 1: Same change as Task 14 Step 1**

```java
// REMOVE:
param.add("app_key", systemConfigProperies.getApp_key());
param.add("secret_key", systemConfigProperies.getSecret_key());

// ADD:
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());
```

---

### Task 16: Update BaseServiceImpl, AppBaseServiceImpl, WhAppBaseServiceImpl

**Files:**
- Modify: search for `BaseServiceImpl.java`, `AppBaseServiceImpl.java`, `WhAppBaseServiceImpl.java` in scm_backend

- [ ] **Step 1: Replace query string credentials with Authorization header in each file**

```java
// BEFORE:
String uploadUrl = systemConfigProperies.getFsUrl() + "?app_key=" + systemConfigProperies.getApp_key() + "&secret_key=" + systemConfigProperies.getSecret_key();

// AFTER:
String uploadUrl = systemConfigProperies.getFsUrl();
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());
```

---

### Task 17: Remove app_key from SystemConfigProperies

**Files:**
- Modify: search for `SystemConfigProperies.java` in scm_backend

- [ ] **Step 1: Remove field and getter/setter**

```java
// REMOVE:
private String app_key;
public String getApp_key() { return app_key; }
public void setApp_key(String app_key) { this.app_key = app_key; }
```

---

### Task 18: Remove app_key from application-dev.yml files in scm_backend

**Files:**
- Modify: `scm-start-parent/scm-main-start/src/main/resources/application-dev.yml`
- Modify: `scm-start-parent/scm-bpm-start/src/main/resources/application-dev.yml`

- [ ] **Step 1: Remove app_key config line from each file**

```yaml
# REMOVE:
app_key: ...
```

`secret_key:` stays unchanged.

---

## Self-Review Checklist

- [x] Task 1: all 6 file deletions from spec covered
- [x] Task 2: FsSecurityConfig — dead imports removed, ISTokenService field removed, Order 4 deleted, Order 2 extended to /api/service/**
- [x] Task 3: SDiskfileServiceImpl ISTokenService removal (gap found in review, now covered)
- [x] Task 4: fs-core pom.xml fs-filemanager dependency (gap found in review, now covered)
- [x] Task 5: UploadFileResultAo @JSONField alias for backward compat (gap found in review, now covered)
- [x] Tasks 6-9: IFsUploadService + FsUploadServiceImpl + FsServiceUploadController + FsOpenUploadController refactor
- [x] Task 10: application-dev.yml fs.url config
- [x] Tasks 11-13: all scm_frontend changes (fsRequest.js + 10 components + 3 env files)
- [x] Tasks 14-18: all scm_backend changes (5 uploadFile methods + SystemConfigProperies + 3 yml files)
- [x] Local storage objectKey: FsUploadServiceImpl uses relative path `datePath + "/" + storedFileName`, NOT `finalFile.toString()`
- [x] URL construction for MinIO/OSS/local all present in Task 7
