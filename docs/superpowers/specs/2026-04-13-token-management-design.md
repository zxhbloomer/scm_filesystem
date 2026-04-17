# 令牌管理系统设计文档

**日期**: 2026-04-13  
**状态**: 待实现  
**作者**: Dane Morvillo

---

## 一、背景与目标

### 背景

当前系统支持多个云存储配置（`s_storage_setting`），但每个用户同一时间只能启用一个。  
外部系统无法通过 API 直接上传文件到本系统管理的云存储。

### 目标

1. **允许同时启用多个存储配置**（移除互斥限制）
2. **令牌管理**：生成带权限控制的密钥，开放给外部系统使用
3. **对外上传 API**：外部系统持令牌密钥，通过单次 multipart 上传文件

---

## 二、数据库设计

### 2.1 修改 s_storage_setting

移除 `enabled` 字段的互斥约束（`toggleEnabled` 不再禁用其他配置），允许多个配置同时启用。

### 2.2 新增 s_token

```sql
CREATE TABLE `s_token` (
  `id`            varchar(128)  NOT NULL COMMENT '令牌ID（UUID）',
  `name`          varchar(128)  NOT NULL COMMENT '令牌名称',
  `secret_key`    varchar(128)  NOT NULL COMMENT '密钥（sk-前缀，唯一）',
  `status`        tinyint(1)    NOT NULL DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `strategy`      varchar(32)   NOT NULL DEFAULT 'weight' COMMENT '存储选择策略 weight:权重随机 failover:故障转移',
  `owner_user_id` varchar(128)  NOT NULL COMMENT '所属用户ID',
  `expire_time`   datetime      NULL DEFAULT NULL COMMENT '过期时间，NULL表示永不过期',
  `allow_ips`     text          NULL COMMENT 'IP白名单，换行分隔，NULL表示不限制',
  `quota`         int           NOT NULL DEFAULT 0 COMMENT '调用次数限制，0表示不限制',
  `used_quota`    int           NOT NULL DEFAULT 0 COMMENT '已使用次数（定期从Redis同步）',
  `remark`        varchar(255)  NULL COMMENT '备注',
  `deleted`       tinyint(1)    NOT NULL DEFAULT 0 COMMENT '逻辑删除 0:未删除 1:已删除',
  `c_time`        datetime      NOT NULL COMMENT '创建时间',
  `u_time`        datetime      NOT NULL COMMENT '更新时间',
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_secret_key` (`secret_key`),
  KEY `idx_owner_user_id` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COMMENT='令牌管理表';
```

### 2.3 新增 s_token_storage

联合主键表，MyBatis Plus 不原生支持联合主键，所有 insert/delete 操作使用自定义 SQL，不使用 `BaseMapper` 内置方法。

```sql
CREATE TABLE `s_token_storage` (
  `token_id`    varchar(128) NOT NULL COMMENT '令牌ID',
  `setting_id`  varchar(128) NOT NULL COMMENT '存储配置ID（s_storage_setting.id）',
  `weight`      int          NOT NULL DEFAULT 1 COMMENT '权重（1-100），strategy=weight时生效',
  PRIMARY KEY (`token_id`, `setting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='令牌存储配置关联表';
```

> 注：`s_token` 表也需加 `COLLATE utf8mb4_unicode_ci`，与项目其他表保持一致。

---

## 三、后端架构

### 3.1 文件清单（严格遵循现有模式）

```
fs-bean/
  entity/fs/STokenEntity.java
  entity/fs/STokenStorageEntity.java
  vo/fs/STokenVo.java

fs-core/
  mapper/fs/STokenMapper.java
  service/fs/ISTokenManageService.java
  serviceimpl/fs/STokenManageServiceImpl.java

fs-api-controller/
  controller/fs/FsTokenController.java        # 内部管理，/api/v1/fs/token/**
  controller/fs/FsOpenUploadController.java   # 对外上传，/api/open/upload

fs-security/
  token/open/BearerTokenAuthenticationFilter.java
  token/open/BearerTokenAuthenticationProvider.java
  token/open/BearerTokenAuthentication.java
```

### 3.2 Entity 设计

**STokenEntity.java**（遵循 SStorageSettingEntity 模式）

```java
@Data
@TableName("s_token")
public class STokenEntity implements Serializable {
    @TableId(value = "id", type = IdType.INPUT)
    private String id;

    @TableField("name")
    private String name;

    @TableField("secret_key")
    private String secret_key;

    @TableField("status")
    private Integer status;  // 1:启用 0:禁用

    @TableField("strategy")
    private String strategy;  // weight / failover

    @TableField("owner_user_id")
    private String owner_user_id;

    @TableField("expire_time")
    private LocalDateTime expire_time;  // null = 永不过期

    @TableField("allow_ips")
    private String allow_ips;  // 换行分隔，null = 不限制

    @TableField("quota")
    private Integer quota;  // 0 = 不限制

    @TableField("used_quota")
    private Integer used_quota;

    @TableField("remark")
    private String remark;

    @TableLogic
    @TableField("deleted")
    private Boolean deleted;

    @TableField(value = "c_time", fill = FieldFill.INSERT, updateStrategy = FieldStrategy.NOT_EMPTY)
    private LocalDateTime c_time;

    @TableField(value = "u_time", fill = FieldFill.INSERT_UPDATE)
    private LocalDateTime u_time;
}
```

**STokenStorageEntity.java**

联合主键，不继承 `BaseMapper`，所有操作通过 `STokenStorageMapper` 自定义 SQL 完成。

```java
@Data
@TableName("s_token_storage")
public class STokenStorageEntity implements Serializable {
    // 无 @TableId，联合主键通过自定义 SQL 操作
    @TableField("token_id")
    private String token_id;

    @TableField("setting_id")
    private String setting_id;

    @TableField("weight")
    private Integer weight;
}
```

新增 `STokenStorageMapper`（独立 Mapper，不继承 BaseMapper）：

```java
@Repository
public interface STokenStorageMapper {
    @Insert("INSERT INTO s_token_storage(token_id, setting_id, weight) VALUES(#{token_id}, #{setting_id}, #{weight})")
    int insert(STokenStorageEntity entity);

    @Delete("DELETE FROM s_token_storage WHERE token_id = #{tokenId}")
    int deleteByTokenId(@Param("tokenId") String tokenId);

    @Select("SELECT ts.token_id, ts.setting_id, ts.weight, "
          + "ss.remark, ss.enabled as setting_enabled, "
          + "sp.name as platform_name, sp.identifier as platform_identifier "
          + "FROM s_token_storage ts "
          + "LEFT JOIN s_storage_setting ss ON ts.setting_id = ss.id AND ss.deleted = 0 "
          + "LEFT JOIN s_storage_platform sp ON ss.platform_identifier = sp.identifier "
          + "WHERE ts.token_id = #{p1} ")
    List<STokenVo.TokenStorageItem> selectByTokenId(@Param("p1") String tokenId);
}
```

### 3.3 Vo 设计

**STokenVo.java**（含关联存储配置列表）

```java
@Data
@NoArgsConstructor
@Schema(name = "令牌管理", description = "令牌管理")
public class STokenVo implements Serializable {
    private String id;
    private String name;
    private String secret_key;       // 列表页脱敏，仅新建/重置时返回明文
    private Integer status;
    private String strategy;
    private String owner_user_id;
    private LocalDateTime expire_time;
    private String allow_ips;
    private Integer quota;
    private Integer used_quota;
    private String remark;
    private LocalDateTime c_time;
    private LocalDateTime u_time;

    // 关联存储配置（含权重）
    private List<TokenStorageItem> storages;

    @Data
    public static class TokenStorageItem {
        private String setting_id;
        private Integer weight;
        private Boolean setting_enabled;  // 关联存储配置是否启用（failover策略需要）
        // 关联查询冗余字段（展示用）
        private String platform_name;
        private String platform_identifier;
        private String remark;
    }

    private PageCondition pageCondition;
}
```

### 3.4 Mapper 设计

**STokenMapper.java**（遵循 SStorageSettingMapper 模式）

注：`selectPage` 需要动态条件，使用 `@Select` + `<script>` 标签，不引入 XML 文件，保持项目规范。

```java
@Repository
public interface STokenMapper extends BaseMapper<STokenEntity> {

    String common_select =
        "  SELECT t.* FROM s_token t WHERE t.deleted = 0 ";

    @Select(common_select + " AND t.owner_user_id = #{p1} ORDER BY t.c_time DESC ")
    List<STokenVo> selectByUserId(@Param("p1") String userId);

    @Select(common_select + " AND t.id = #{p1} ")
    STokenVo selectById_(@Param("p1") String id);

    // 注意：common_select 已包含 deleted=0，此处额外过滤 status=1
    @Select(common_select + " AND t.secret_key = #{p1} AND t.status = 1 ")
    STokenEntity selectBySecretKey(@Param("p1") String secretKey);

    @Select("<script>"
          + "SELECT t.* FROM s_token t WHERE t.deleted = 0 "
          + "AND t.owner_user_id = #{p1.owner_user_id} "
          + "<if test='p1.name != null and p1.name != \"\"'>"
          + "  AND t.name LIKE CONCAT('%', #{p1.name}, '%') "
          + "</if>"
          + "ORDER BY t.c_time DESC"
          + "</script>")
    IPage<STokenVo> selectPage(Page page, @Param("p1") STokenVo searchCondition);
}
```

### 3.5 Service 接口

**ISTokenManageService.java**

```java
public interface ISTokenManageService extends IBaseService<STokenEntity> {
    IPage<STokenVo> selectPage(STokenVo searchCondition);
    STokenVo selectById_(String id);
    List<STokenVo> selectByUserId(String userId);

    // 新建令牌（自动生成 secret_key，返回含明文密钥的 Vo）
    InsertResultAo<STokenVo> insert(STokenVo vo);

    // 编辑令牌（名称、策略、过期时间、IP白名单、配额、备注、关联存储）
    UpdateResultAo<Integer> update(STokenVo vo);

    // 删除令牌（逻辑删除，同时清 Redis 缓存）
    DeleteResultAo<Integer> deleteById_(String id);

    // 启用/禁用（同时清 Redis 缓存）
    UpdateResultAo<Integer> toggleStatus(String id, Integer status);

    // 重置密钥（生成新 sk-，清旧 Redis 缓存）
    UpdateResultAo<String> resetSecretKey(String id);

    // 对外上传时的令牌校验（含 Redis 缓存、配额原子递增）
    STokenVo validateAndConsume(String secretKey, String clientIp);

    // 选择存储配置（根据 strategy + weight）
    SStorageSettingVo selectStorage(STokenVo token);
}
```

### 3.6 ServiceImpl 关键逻辑

**密钥生成**
```java
private String generateSecretKey() {
    return "sk-" + UUID.randomUUID().toString().replace("-", "")
         + UUID.randomUUID().toString().replace("-", "");
}
```

**validateAndConsume（核心校验链）**

```
1. 查 Redis fs:token:meta:{secretKey} → miss 则：
   a. 查 DB selectBySecretKey（含 deleted=0 AND status=1）
   b. 查 STokenStorageMapper.selectByTokenId 获取关联存储列表
   c. 组装完整 STokenVo 序列化为 JSON 写入 Redis，TTL 5分钟
2. 检查 status == 1（缓存中已过滤，但仍需二次确认防止缓存脏读）
3. 检查 expire_time（null 跳过，否则比较当前时间，过期返回 TOKEN_EXPIRED）
4. 检查 allow_ips（null 跳过，否则校验 clientIp 是否在白名单，支持精确 IP，不支持 CIDR）
5. 检查 quota（0 跳过，否则用 Lua 脚本原子执行：
   local cur = redis.call('INCR', KEYS[1])
   if tonumber(ARGV[1]) > 0 and cur > tonumber(ARGV[1]) then
     redis.call('DECR', KEYS[1])
     return -1
   end
   return cur
   返回 -1 则拒绝，返回 TOKEN_QUOTA_EXCEEDED）
6. 返回完整 STokenVo（含 storages 列表，供 selectStorage 使用）
```

**selectStorage（存储选择）**

```
strategy = weight:
  - 过滤 storages 中 setting_enabled=true 的项
  - 按权重加权随机选一个 setting_id
  - 若无可用存储，抛出 NO_AVAILABLE_STORAGE 错误

strategy = failover:
  - 过滤 storages 中 setting_enabled=true 的项
  - 按 weight 升序排列（weight 越小优先级越高）
  - 取第一个（最高优先级的可用存储）
  - 若无可用存储，抛出 NO_AVAILABLE_STORAGE 错误
```

**insert() 事务范围**

```java
@Transactional(rollbackFor = Exception.class)
public InsertResultAo<STokenVo> insert(STokenVo vo) {
    // 1. 构建 entity，手动设置 deleted=false（MyBatisAutoFillHandel 不自动填充 deleted）
    STokenEntity entity = new STokenEntity();
    entity.setId(UUID.randomUUID().toString().replace("-", ""));
    entity.setDeleted(false);
    entity.setStatus(1);
    // ... 其他字段
    entity.setSecret_key(generateSecretKey());
    mapper.insert(entity);

    // 2. 批量插入关联存储（自定义 SQL，不用 BaseMapper）
    if (vo.getStorages() != null) {
        vo.getStorages().forEach(item -> {
            STokenStorageEntity ts = new STokenStorageEntity();
            ts.setToken_id(entity.getId());
            ts.setWeight(item.getWeight());
            ts.setSetting_id(item.getSetting_id());
            tokenStorageMapper.insert(ts);
        });
    }

    // 3. 返回含明文 secret_key 的 Vo（仅此时返回明文）
    STokenVo result = new STokenVo();
    BeanUtilsSupport.copyProperties(entity, result);
    return InsertResultUtil.OK(result);
}
```

**deleteById_() 事务范围**

```java
@Transactional(rollbackFor = Exception.class)
public DeleteResultAo<Integer> deleteById_(String id) {
    STokenEntity entity = mapper.selectById(id);
    // 1. 先清 Redis 缓存（用旧 secretKey）
    redisTemplate.delete("fs:token:meta:" + entity.getSecret_key());
    // 2. 逻辑删除 s_token
    entity.setDeleted(true);
    mapper.updateById(entity);
    // 3. 物理删除 s_token_storage 关联记录
    tokenStorageMapper.deleteByTokenId(id);
    return DeleteResultUtil.OK(1);
}
```

**resetSecretKey() 操作顺序**

```java
@Transactional(rollbackFor = Exception.class)
public UpdateResultAo<String> resetSecretKey(String id) {
    STokenEntity entity = mapper.selectById(id);
    String oldKey = entity.getSecret_key();
    String newKey = generateSecretKey();
    // 1. 先清旧 key 的 Redis 缓存
    redisTemplate.delete("fs:token:meta:" + oldKey);
    // 2. 再更新 DB
    entity.setSecret_key(newKey);
    mapper.updateById(entity);
    return UpdateResultUtil.OK(newKey);  // 返回明文新密钥
}
```

**密钥脱敏（在 ServiceImpl 列表查询中处理，不依赖前端）**

```java
// selectByUserId 返回前对 secret_key 做掩码
list.forEach(vo -> vo.setSecret_key(maskSecretKey(vo.getSecret_key())));

private String maskSecretKey(String key) {
    if (key == null || key.length() <= 8) return "****";
    return key.substring(0, 8) + "****" + key.substring(key.length() - 4);
}
```

### 3.7 Controller 设计

**FsTokenController.java**（内部管理，需登录）

```java
@RestController
@RequestMapping("/api/v1/fs/token")
@Tag(name = "令牌管理")
public class FsTokenController extends SystemBaseController {

    @GetMapping("/list")          // 分页列表
    @PostMapping                  // 新建
    @PutMapping                   // 编辑
    @DeleteMapping("/{id}")       // 删除
    @PostMapping("/{id}/reset")   // 重置密钥
    @PostMapping("/{id}/toggle")  // 启用/禁用
}
```

**FsOpenUploadController.java**（对外，/api/open/**）

```java
@RestController
@RequestMapping("/api/open")
@Tag(name = "开放上传接口")
public class FsOpenUploadController {

    @Autowired
    private ISTokenManageService tokenManageService;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    public ResponseEntity<ApiJsonResultAo<UploadResultVo>> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path,
            HttpServletRequest request) {

        // 1. 从 SecurityContext 取已认证的令牌（BearerTokenAuthenticationProvider 已完成校验）
        BearerTokenAuthentication auth =
            (BearerTokenAuthentication) SecurityContextHolder.getContext().getAuthentication();
        STokenVo token = (STokenVo) auth.getPrincipal();

        // 2. 选择存储配置
        SStorageSettingVo storageSetting = tokenManageService.selectStorage(token);
        if (storageSetting == null) {
            return ResponseEntity.ok(ApiResultUtil.error(TokenErrorEnum.NO_AVAILABLE_STORAGE));
        }

        // 3. 上传文件到对应存储（调用 filemanager 模块）
        // ... 写入 s_diskfile，user_id = token.getOwner_user_id()

        // 4. 返回结果
        UploadResultVo result = new UploadResultVo();
        result.setFileId(fileId);
        result.setFileName(originalName);
        result.setFileSize(file.getSize());
        result.setObjectKey(objectKey);
        return ResponseEntity.ok(ApiResultUtil.OK(result));
    }
}
```

**UploadResultVo.java**（新增，放在 `fs-bean/vo/fs/`）

```java
@Data
public class UploadResultVo implements Serializable {
    private String fileId;
    private String fileName;
    private Long fileSize;
    private String objectKey;
}
```

**上传文件的 user_id**：使用令牌的 `owner_user_id`，即令牌创建者的用户 ID。上传的文件归属于令牌所有者，可在文件管理页面看到。

**文件大小限制**：在 `application.yml` 中配置（默认 Spring Boot 限制 1MB 需要显式放开）：
```yaml
spring:
  servlet:
    multipart:
      max-file-size: 500MB
      max-request-size: 500MB
```

---

## 四、安全链设计

### 4.1 新增 BearerTokenAuthenticationFilter

```java
// 解析 Authorization: Bearer sk-xxx
// 放入 BearerTokenAuthentication（isAuthenticated=false）到 SecurityContext
// 交给 BearerTokenAuthenticationProvider 验证
```

### 4.2 新增安全链（Order 2，在 formLogin 之前）

```java
@Bean
@Order(2)
public SecurityFilterChain openApiFilterChain(HttpSecurity http) throws Exception {
    http
        .securityMatcher("/api/open/**")
        .addFilterBefore(new CorsFilter(), ChannelProcessingFilter.class)
        .addFilterAfter(new BearerTokenAuthenticationFilter(), BasicAuthenticationFilter.class)
        .authenticationManager(new ProviderManager(
            List.of(new BearerTokenAuthenticationProvider(tokenManageService))))
        .authorizeHttpRequests(auth -> auth.anyRequest().authenticated())
        .csrf(AbstractHttpConfigurer::disable)
        .sessionManagement(session -> session.sessionCreationPolicy(SessionCreationPolicy.STATELESS));
    return http.build();
}
```

原有安全链 Order 调整：
- formLogin: Order 1 → **Order 1**（不变）
- staticResource: Order 2 → **Order 3**（新增 `/token/**` 路径）
- apiToken: Order 3 → **Order 4**

### 4.3 错误响应统一格式

扩展现有 `ApiResultEnum`，新增令牌相关业务错误码（与现有体系一致，HTTP 200 + JSON body 中的 code）：

```java
TOKEN_MISSING(4010, "未提供令牌"),
TOKEN_INVALID(4011, "令牌无效或已禁用"),
TOKEN_EXPIRED(4012, "令牌已过期"),
TOKEN_IP_FORBIDDEN(4013, "IP不在白名单"),
TOKEN_QUOTA_EXCEEDED(4014, "调用次数已达上限"),
NO_AVAILABLE_STORAGE(4015, "无可用存储配置"),
```

`BearerTokenAuthenticationProvider` 校验失败时，通过 `ResultExceptionTranslationFilter`（参考现有 `apiTokenFilterChain` 的模式）返回统一 JSON 格式，不返回 HTTP 4xx。

---

## 五、前端设计

### 5.1 新增页面 /token

```
fs-web/src/pages/token/
  index.tsx                    # 令牌列表页（参考 storage/index.tsx）
  components/
    TokenCard.tsx              # 令牌卡片（参考 StorageSettingCard.tsx）
    CreateTokenDialog.tsx      # 新建令牌弹窗
    EditTokenDialog.tsx        # 编辑令牌弹窗（含存储配置权重设置）
```

### 5.2 新增 API 和类型

```
fs-web/src/api/token.ts
fs-web/src/types/token.ts
```

**token.ts 类型**
```typescript
export interface Token {
  id: string
  name: string
  secret_key: string        // 列表页后端已脱敏（sk-xxxxxxxx****xxxx），仅新建/重置时返回明文
  status: number            // 1:启用 0:禁用
  strategy: 'weight' | 'failover'
  owner_user_id: string
  expire_time: string | null
  allow_ips: string | null
  quota: number             // 0=不限制
  used_quota: number
  remark?: string
  storages?: TokenStorageItem[]  // 列表查询可能不含，详情查询才含
  c_time: string
  u_time: string
}

export interface TokenStorageItem {
  setting_id: string
  weight: number
  platform_name: string
  platform_identifier: string
  remark?: string
}

export interface CreateTokenParams {
  name: string
  strategy: 'weight' | 'failover'
  expire_time?: string | null
  allow_ips?: string
  quota?: number
  remark?: string
  storages: { setting_id: string; weight: number }[]
}
```

### 5.3 路由注册

`FsSecurityConfig.staticResourceFilterChain` 新增 `/token` 和 `/token/**` 两个路径（精确匹配，与现有列表保持一致）。

`fs-web` 路由配置新增 `/token` 页面入口（参考 `/storage` 路由写法）。

导航菜单：修改 `fs-web/src/components/layout/AppSidebar.tsx`（或对应侧边栏组件），在"存储管理"菜单项后新增"令牌管理"入口，路由指向 `/token`。

---

## 六、Redis 方案

### Key 设计

Redis key 统一加 `fs:` 命名空间前缀，与项目 Spring Session 命名空间 `XINYIRUN_FS_SESSION_REDIS_KEY` 隔离。

| Key | 类型 | 内容 | TTL |
|-----|------|------|-----|
| `fs:token:meta:{secretKey}` | String (JSON) | 令牌元数据 + 关联存储列表 | 5分钟 |
| `fs:token:quota:{tokenId}` | String (int) | 已用次数计数器 | 与 expire_time 对齐；**永不过期令牌不设 TTL**（避免计数丢失） |

### 配额同步

Quartz Job `TokenQuotaSyncJob`，每分钟执行，使用 `GETDEL` 原子读取并删除，避免同步窗口内计数继续增加导致数据丢失：

```
SCAN fs:token:quota:* 
→ 对每个 key 执行 GETDEL（原子读取并删除）
→ 批量 UPDATE s_token SET used_quota = used_quota + delta WHERE id = ?
```

> 注：`GETDEL` 后 Redis key 消失，下次请求会重新 INCR 从 0 开始，但 MySQL 已累加了之前的值，总量正确。

---

## 七、变更影响

### 7.1 移除存储配置互斥限制

`SStorageSettingServiceImpl.toggleEnabled()` 移除"禁用其他已启用配置"的逻辑。  
前端 `StorageSettingCard.tsx` 的 toggle 确认文案相应调整（不再提示"其他配置将被禁用"）。

### 7.2 安全链 Order 调整

`FsSecurityConfig` 中 `staticResourceFilterChain` 从 Order 2 改为 Order 3，`apiTokenFilterChain` 从 Order 3 改为 Order 4。新增 `openApiFilterChain` 为 Order 2。

---

## 八、@MapperScan 覆盖确认

`MybatisPlusConfig.java` 中已有 `@MapperScan("com.xinyirun.fs.core.mapper")`，通配扫描覆盖子包 `com.xinyirun.fs.core.mapper.fs`。`STokenMapper` 和 `STokenStorageMapper` 放在此包下，**无需修改任何扫描配置**。

---

## 九、实现顺序

1. 数据库：执行建表 SQL（s_token、s_token_storage），修改 application.yml 文件上传大小限制
2. 后端 Bean 层：STokenEntity、STokenStorageEntity、STokenVo、UploadResultVo
3. 后端 Core 层：STokenMapper、STokenStorageMapper、ISTokenManageService、STokenManageServiceImpl
4. 后端安全层：BearerTokenAuthentication、BearerTokenAuthenticationFilter、BearerTokenAuthenticationProvider + FsSecurityConfig Order 调整 + ApiResultEnum 新增错误码
5. 后端 Controller 层：FsTokenController、FsOpenUploadController
6. 前端：types/token.ts、api/token.ts、pages/token/、路由注册、导航菜单
7. Redis：TokenQuotaSyncJob（Quartz 定时任务）
