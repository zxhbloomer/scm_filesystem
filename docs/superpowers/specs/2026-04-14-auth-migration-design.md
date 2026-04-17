# Auth Migration Design: app_key+secret_key → Bearer Token

**Date:** 2026-04-14  
**Status:** Pending approval

---

## Goal

Replace the legacy dual-key (`app_key` + `secret_key` POST params) authentication system with Bearer Token (`Authorization: Bearer <secret_key>` header) across all three systems: scm_filesystem, scm_frontend, scm_backend.

Delete all legacy code. No backwards compatibility shims.

---

## Current State

### Authentication flow (old)

```
caller → POST /api/service/v1/upload?app_key=xxx&secret_key=xxx
       → TokenAuthenticationFilter (extracts params)
       → TokenAuthenticationProvider → STokenServiceImpl
       → validates against s_app_config table (currently empty — 0 rows in fs.s_app_config)
       → FileUploadDownloadApiController
       → returns UploadFileResultAo { fileUuid, fileName, file_size, url, internal_url }
```

### Authentication flow (new, already exists for /api/open/**)

```
caller → POST /api/open/upload + Authorization: Bearer <secret_key>
       → BearerTokenAuthenticationFilter (extracts header)
       → BearerTokenAuthenticationProvider → ISTokenManageService
       → validates against s_token table (quota, expiry, IP whitelist)
       → FsOpenUploadController
       → returns UploadResultVo { fileId, fileName, fileSize, objectKey }  ← missing url/internal_url
```

---

## Target State

All callers use Bearer Token. The `/api/service/v1/upload` path is preserved (callers don't change URLs). A new thin controller handles `/api/service/v1/upload`, delegates to shared upload service logic. Both `/api/open/**` and `/api/service/**` are protected by the Bearer Token filter chain.

```
caller → POST /api/service/v1/upload + Authorization: Bearer <secret_key>
       → BearerTokenAuthenticationFilter
       → BearerTokenAuthenticationProvider → ISTokenManageService
       → FsServiceUploadController (new, delegates to FsUploadService)
       → returns UploadFileResultAo { fileUuid, fileName, file_size, url, internal_url }
```

---

## Architecture

### scm_filesystem changes

#### 1. Delete legacy components

| File | Action |
|------|--------|
| `fs-security/.../token/api/TokenAuthenticationFilter.java` | DELETE |
| `fs-core/.../service/sys/app/token/ISTokenService.java` | DELETE |
| `fs-core/.../serviceimpl/sys/app/token/STokenServiceImpl.java` | DELETE |
| `fs-api-controller/.../FileUploadDownloadApiController.java` | DELETE |
| `fs-api-controller/.../FileExportApiController.java` | DELETE |
| `fs-api-controller/.../FileBackupApiController.java` | DELETE |

> **Note:** `TokenAuthenticationProvider` and `ResultExceptionTranslationFilter` do NOT exist as separate files — they are only referenced via dead imports in `FsSecurityConfig` (lines 18–20). These imports are removed in step 2 below, not as file deletions.

#### 2. FsSecurityConfig — remove Order 4, extend Order 2, clean up dead references

**Remove:**
- The entire Order 4 `@Bean openApiServiceFilterChain` method (the `/api/service/**` chain using `TokenAuthenticationFilter`)
- The `@Autowired ISTokenService tokenService` field — this bean no longer exists after deletion; leaving it causes `NoSuchBeanDefinitionException` at startup
- All imports for `TokenAuthenticationFilter`, `TokenAuthenticationProvider`, `ResultExceptionTranslationFilter`, `ISTokenService`

> **Note:** `TokenAuthenticationProvider` and `ResultExceptionTranslationFilter` are dead imports only — their class files do not exist on disk. The project currently fails to compile because of these dangling imports. Removing the imports in this step fixes the compile error.

**Modify Order 2** to cover both `/api/open/**` and `/api/service/**`:

```java
@Bean
@Order(2)
public SecurityFilterChain openApiFilterChain(HttpSecurity http) throws Exception {
    BearerTokenAuthenticationFilter bearerFilter = new BearerTokenAuthenticationFilter();
    BearerTokenAuthenticationProvider bearerProvider = new BearerTokenAuthenticationProvider(tokenManageService);
    http
        .securityMatcher("/api/open/**", "/api/service/**")   // ← add /api/service/**
        .addFilterBefore(bearerFilter, UsernamePasswordAuthenticationFilter.class)
        .authenticationProvider(bearerProvider)
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .sessionManagement(s -> s.sessionCreationPolicy(SessionCreationPolicy.STATELESS))
        .csrf(AbstractHttpConfigurer::disable);
    return http.build();
}
```

#### 3. Remove ISTokenService from SDiskfileServiceImpl

`SDiskfileServiceImpl` has `@Autowired ISTokenService iSTokenService` (line 52) which is unused after the legacy controllers are deleted. Remove the import and the field.

#### 4. Add fs-filemanager dependency to fs-core/pom.xml

`FsUploadServiceImpl` calls `MinioStorageUploader` which lives in `fs-filemanager`. Add to `fs-core/pom.xml`:

```xml
<dependency>
    <groupId>com.xinyirun.fs</groupId>
    <artifactId>fs-filemanager</artifactId>
</dependency>
```

#### 5. Extract upload logic to FsUploadService

`FsOpenUploadController` currently has all upload logic inline. Before adding a second controller, extract the core logic to a new Spring service:

**New file:** `fs-core/.../service/fs/IFsUploadService.java`  
**New file:** `fs-core/.../serviceimpl/fs/FsUploadServiceImpl.java`

The service takes `(MultipartFile file, STokenVo token, String path)` and returns `UploadFileResultAo`.

#### 6. Add FsServiceUploadController at /api/service/v1/upload

**New file:** `fs-api-controller/.../FsServiceUploadController.java`

```java
@RestController
@RequestMapping("/api/service/v1")
public class FsServiceUploadController {

    @Autowired
    private IFsUploadService uploadService;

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

`FsOpenUploadController` is refactored to also delegate to `IFsUploadService`.

#### 5. UploadFileResultAo — url and internal_url construction

The response must include `url` and `internal_url`. Construction rules per platform:

**config_data JSON schema** (confirmed from database):

```json
// minio
{
  "endpoint": "http://localhost:19000",
  "accessKey": "minioadmin",
  "secretKey": "minioadmin",
  "bucketName": "scm-bucket",
  "region": "",
  "publicEndpoint": "http://localhost:19000"   // ← NEW field to add for public URL
}

// aliyun_oss
{
  "endpoint": "oss-cn-shanghai.aliyuncs.com",
  "accessKey": "...",
  "secretKey": "...",
  "bucketName": "...",
  "customDomain": ""   // optional CDN domain
}

// local — no config_data needed
```

**URL construction logic in FsUploadServiceImpl:**

```java
// MinIO
String publicEndpoint = cfg.getOrDefault("publicEndpoint", cfg.get("endpoint")).toString();
url          = publicEndpoint + "/" + bucketName + "/" + objectKey;
internal_url = cfg.get("endpoint") + "/" + bucketName + "/" + objectKey;

// Aliyun OSS
String customDomain = (String) cfg.get("customDomain");
if (customDomain != null && !customDomain.isEmpty()) {
    url = "https://" + customDomain + "/" + objectKey;
} else {
    url = "https://" + bucketName + "." + endpoint + "/" + objectKey;
}
internal_url = url;  // OSS has no separate internal endpoint

// Local
// objectKey is stored as relative path (YYYY/MM/DD/filename) — see Issue 7 fix below
url          = fsBaseUrl + "/" + objectKey;   // fsBaseUrl from application.yml: fs.url.base-url
internal_url = fsInternalUrl + "/" + objectKey;  // fs.url.internal-base-url
```

**New config properties** to add to `application-dev.yml`:

```yaml
fs:
  url:
    base-url: http://localhost:8089/fs/files        # public base URL for local files
    internal-base-url: http://localhost:8089/fs/files  # internal base URL (same in dev)
```

#### 6. Fix local storage objectKey — store relative path, not absolute

Current bug in `FsOpenUploadController.uploadToLocal()`:
```java
return finalFile.toString();  // returns absolute path like D:\fs-data\2026\04\14\abc.pdf
```

Fix: return relative path only:
```java
return datePath + "/" + storedFileName;  // e.g. 2026/04/14/abc123.pdf
```

The absolute path is reconstructed when needed: `Paths.get(storageDataDir, objectKey)`.

#### 9. UploadFileResultAo field naming — fileUuid vs fileId

`UploadFileResultAo` has `fileUuid` (Java field name). `FsOpenUploadController` currently returns `UploadResultVo` which has `fileId`. After migration both `/api/open/upload` and `/api/service/v1/upload` return `UploadFileResultAo`.

`scm_backend`'s `BaseServiceImpl` reads `data.url` (string extraction via Fastjson), not `fileId`/`fileUuid`, so the rename does not break backend file URL resolution.

However, to avoid breaking any callers that read `fileId` from the response, add a JSON alias to `UploadFileResultAo`:

```java
@JSONField(name = "fileId")
private String fileUuid;
```

This makes the JSON response emit `fileId` (backward-compatible) while the Java field stays `fileUuid`. Verify with a test after implementation.

---

### scm_frontend changes

**Single file change: `src/utils/fsRequest.js`** — add Bearer Token header in request interceptor:

```js
service.interceptors.request.use(config => {
  config.headers['Authorization'] = 'Bearer ' + import.meta.env.VITE_FILE_SYSTEM_SECRET_KEY
  return config
})
```

**`.env.development`, `.env.staging`, `.env.test1`:**
- `VITE_FILE_SYSTEM_SECRET_KEY` already exists in all three files with value `1d7ee618-2fcb-5ec3-b0b2-d6df9115301d` — **no change needed**
- Remove `VITE_FILE_SYSTEM_APP_KEY` from all three files

**10 component files** — remove credential params (app_key/secret_key from FormData or query string):

| File | Change |
|------|--------|
| `src/components/10_file/SimpleUpload/index.vue` | Remove `?app_key=...&secret_key=...` from URL |
| `src/components/10_file/SimpleUploadMutilFile/index.vue` | Remove `?app_key=...&secret_key=...` from URL |
| `src/components/10_file/SimpleApkUpload/index.vue` | Remove `param.append('app_key'...)` and `param.append('secret_key'...)` |
| `src/components/50_preview_card/preview_card_new.vue` | Remove `param.append('app_key'...)` and `param.append('secret_key'...)` |
| `src/components/50_preview_card/preview_card_zl.vue` | Same |
| `src/components/50_preview_card/preview_card_video_zl.vue` | Same |
| `src/components/CropPicture/cropPrcture.vue` | Same |
| `src/components/markdown/editor.vue` | Same |
| `src/views/20_master/user/userAvatar.vue` | Same |
| `src/components/70_ai/components/chat/input/ChatInputWrap.vue` | Remove `?app_key=...&secret_key=...` from URL |

---

### scm_backend changes

#### uploadFile() methods — 5 files

Remove credential params, add Authorization header:

**SystemBaseController.java and AppBaseController.java** (FormData pattern):
```java
// DELETE these two lines:
param.add("app_key", systemConfigProperies.getApp_key());
param.add("secret_key", systemConfigProperies.getSecret_key());

// ADD to headers:
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());
```

**BaseServiceImpl.java, AppBaseServiceImpl.java, WhAppBaseServiceImpl.java** (query string pattern):
```java
// CHANGE from:
String uploadUrl = systemConfigProperies.getFsUrl() + "?app_key=...&secret_key=...";

// TO:
String uploadUrl = systemConfigProperies.getFsUrl();
headers.set("Authorization", "Bearer " + systemConfigProperies.getSecret_key());
```

#### getFileSystemUrl() in SystemBaseController — fix or remove

`SystemBaseController.getFileSystemUrl(String urlWithoutKey)` currently appends `?app_key=...&secret_key=...`. After migration this method generates invalid auth URLs.

Determine usage: search all callers of `getFileSystemUrl()`. If callers are constructing download/preview URLs that go through the Bearer Token filter chain, replace with a method that adds the Bearer header instead (not applicable for URL construction — Bearer auth is header-based, not URL-based). If the URLs are used for browser redirects or `<img src>`, Bearer Token cannot be used and a different access mechanism is needed (e.g., signed URLs or session-based access).

**Action:** Search all callers of `getFileSystemUrl()` in scm_backend. If none exist, delete the method. If callers exist, evaluate case by case.

`getBusinessCenterUrl()` calls `isAppConfigService.getDataByAppCode()` — this is for a different service (business center), not scm_filesystem. Leave it unchanged.

#### SystemConfigProperies.java

Remove `app_key` field and its getter/setter.

#### application-dev.yml (3 files)

Remove `app_key:` config line from:
- `scm-start-parent/scm-main-start/src/main/resources/application-dev.yml`
- `scm-start-parent/scm-bpm-start/src/main/resources/application-dev.yml`
- Any other start modules with the same config

---

## Data Flow After Migration

```
scm_frontend (fsRequest.js adds header automatically)
  → Authorization: Bearer 1d7ee618-2fcb-5ec3-b0b2-d6df9115301d
  → POST /fs/api/service/v1/upload + file

scm_backend (SystemBaseController / BaseServiceImpl add header)
  → Authorization: Bearer 1d7ee618-2fcb-5ec3-b0b2-d6df9115301d
  → POST /fs/api/service/v1/upload + file

scm_filesystem:
  Order 2 filter chain matches /api/service/**
  → BearerTokenAuthenticationFilter extracts token from header
  → BearerTokenAuthenticationProvider.validateAndConsume()
    → checks s_token: status=1, not expired, quota not exceeded
    → selects storage via s_token_storage (weight/failover)
  → FsServiceUploadController → FsUploadServiceImpl
    → uploads to MinIO/OSS/local
    → saves to s_diskfile
    → returns UploadFileResultAo { fileUuid, fileName, file_size, url, internal_url }
```

---

## Error Handling

- Missing Authorization header → `BearerTokenAuthenticationFilter` returns HTTP 200 + JSON error body (pre-existing design — `scm_backend` callers will get NPE on `data.url` if they don't check `code` field first; this is a pre-existing issue, not introduced by this migration)
- Invalid token → same as above
- Quota exceeded → `ISTokenManageService.validateAndConsume()` throws `ApiBusinessException` → JSON error response
- Storage failure → caught in controller, returns `ApiResultEnum.UNKONW_ERROR`

**Known pre-existing issue (not in scope):** Quota counter in Redis is incremented before upload completes. If upload fails, quota is consumed but no file stored. Tracked as follow-up.

---

## What Is NOT Changed

- `/api/v1/**` form login chain (Order 1) — untouched
- `s_token` table schema — no changes
- `s_token_storage` table schema — no changes
- `ISTokenManageService` / `BearerTokenAuthenticationFilter` / `BearerTokenAuthenticationProvider` — untouched
- All other scm_filesystem controllers (`FsFileController`, `FsHomeController`, etc.) — untouched
- `getBusinessCenterUrl()` in scm_backend — untouched (different service)

---

## File Change Summary

| Project | Files deleted | Files modified | Files added |
|---------|--------------|----------------|-------------|
| scm_filesystem | 6 (TokenAuthenticationFilter, ISTokenService, STokenServiceImpl, FileUploadDownloadApiController, FileExportApiController, FileBackupApiController) | FsSecurityConfig + FsOpenUploadController + SDiskfileServiceImpl + fs-core/pom.xml + application-dev.yml | IFsUploadService, FsUploadServiceImpl, FsServiceUploadController |
| scm_frontend | 0 | fsRequest.js + 10 components + 3 .env files | 0 |
| scm_backend | 0 | 5 uploadFile() files + SystemConfigProperies + 3 application-dev.yml | 0 |

> **Note:** `TokenAuthenticationProvider.java` and `ResultExceptionTranslationFilter.java` are NOT in the delete list — these files do not exist on disk. Their dead imports in `FsSecurityConfig` are removed as part of the FsSecurityConfig modification step.
