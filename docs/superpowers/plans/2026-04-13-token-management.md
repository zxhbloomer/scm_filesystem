# Token Management Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** 实现令牌管理系统，支持多存储配置同时启用、令牌 CRUD、对外开放上传 API。

**Architecture:** 后端遵循现有 Entity→Vo→Mapper→Service→ServiceImpl→Controller 分层；新增 `/api/open/**` 安全链使用 Bearer Token 认证（Order 2）；前端参考 `/storage` 页面模式新增 `/token` 页面。

**Tech Stack:** Java 17 / Spring Boot / MyBatis Plus / Spring Security / Redis (Lettuce) / React 18 / TypeScript / TanStack Query / shadcn/ui

---

## File Map

### 新建
| 文件 | 职责 |
|------|------|
| `fs-bean/.../entity/fs/STokenEntity.java` | 令牌主表 Entity |
| `fs-bean/.../entity/fs/STokenStorageEntity.java` | 令牌存储关联表 Entity |
| `fs-bean/.../vo/fs/STokenVo.java` | 令牌 VO（含关联存储列表） |
| `fs-bean/.../vo/fs/UploadResultVo.java` | 对外上传返回结果 VO |
| `fs-core/.../mapper/fs/STokenMapper.java` | 令牌主表 Mapper（继承 BaseMapper） |
| `fs-core/.../mapper/fs/STokenStorageMapper.java` | 关联表 Mapper（不继承 BaseMapper，全自定义 SQL） |
| `fs-core/.../service/fs/ISTokenManageService.java` | 令牌 Service 接口 |
| `fs-core/.../serviceimpl/fs/STokenManageServiceImpl.java` | 令牌 Service 实现 |
| `fs-security/.../token/open/BearerTokenAuthentication.java` | Bearer Token 认证对象 |
| `fs-security/.../token/open/BearerTokenAuthenticationFilter.java` | 解析 Authorization: Bearer sk-xxx |
| `fs-security/.../token/open/BearerTokenAuthenticationProvider.java` | 验证令牌并消费配额 |
| `fs-api-controller/.../controller/fs/FsTokenController.java` | 内部令牌管理 CRUD |
| `fs-api-controller/.../controller/fs/FsOpenUploadController.java` | 对外上传接口 |
| `fs-web/src/types/token.ts` | 前端令牌类型定义 |
| `fs-web/src/api/token.ts` | 前端令牌 API 调用 |
| `fs-web/src/pages/token/index.tsx` | 令牌列表页 |
| `fs-web/src/pages/token/components/TokenCard.tsx` | 令牌卡片组件 |
| `fs-web/src/pages/token/components/CreateTokenDialog.tsx` | 新建令牌弹窗 |
| `fs-web/src/pages/token/components/EditTokenDialog.tsx` | 编辑令牌弹窗 |

### 修改
| 文件 | 修改内容 |
|------|---------|
| `00_doc/fs_web_migration.sql` | 新增 s_token、s_token_storage 建表 SQL |
| `fs-start/.../resources/application-dev.yml` | 新增 multipart 大小限制 |
| `fs-core/.../serviceimpl/fs/SStorageSettingServiceImpl.java` | 移除 toggleEnabled 互斥逻辑 |
| `fs-security/.../config/FsSecurityConfig.java` | 新增 openApiFilterChain Order 2，原 Order 2→3，Order 3→4 |
| `fs-web/src/router/index.tsx` | 新增 /token 路由 |
| `fs-web/src/components/layout/data/sidebar-data.ts` | 新增"令牌管理"导航项 |
| `fs-web/src/pages/storage/components/StorageSettingCard.tsx` | 调整 toggle 确认文案 |

---

## Task 1: 数据库建表 + 配置

**Files:**
- Modify: `00_doc/fs_web_migration.sql`
- Modify: `fs-start/src/main/resources/application-dev.yml`

- [ ] **Step 1: 追加建表 SQL 到迁移文件末尾**

```sql
-- ============================================================
-- 令牌管理系统 2026-04-13
-- ============================================================
CREATE TABLE `s_token` (
  `id`            varchar(128)  NOT NULL COMMENT '令牌ID（UUID）',
  `name`          varchar(128)  NOT NULL COMMENT '令牌名称',
  `secret_key`    varchar(128)  NOT NULL COMMENT '密钥（sk-前缀，唯一）',
  `status`        tinyint(1)    NOT NULL DEFAULT 1 COMMENT '状态 1:启用 0:禁用',
  `strategy`      varchar(32)   NOT NULL DEFAULT 'weight' COMMENT 'weight:权重随机 failover:故障转移',
  `owner_user_id` varchar(128)  NOT NULL COMMENT '所属用户ID',
  `expire_time`   datetime      NULL DEFAULT NULL COMMENT '过期时间，NULL=永不过期',
  `allow_ips`     text          NULL COMMENT 'IP白名单，换行分隔，NULL=不限制',
  `quota`         int           NOT NULL DEFAULT 0 COMMENT '调用次数限制，0=不限制',
  `used_quota`    int           NOT NULL DEFAULT 0 COMMENT '已使用次数（定期从Redis同步）',
  `remark`        varchar(255)  NULL,
  `deleted`       tinyint(1)    NOT NULL DEFAULT 0,
  `c_time`        datetime      NOT NULL,
  `u_time`        datetime      NOT NULL,
  PRIMARY KEY (`id`),
  UNIQUE KEY `uk_secret_key` (`secret_key`),
  KEY `idx_owner_user_id` (`owner_user_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='令牌管理表';

CREATE TABLE `s_token_storage` (
  `token_id`    varchar(128) NOT NULL COMMENT '令牌ID',
  `setting_id`  varchar(128) NOT NULL COMMENT '存储配置ID',
  `weight`      int          NOT NULL DEFAULT 1 COMMENT '权重1-100',
  PRIMARY KEY (`token_id`, `setting_id`)
) ENGINE=InnoDB DEFAULT CHARSET=utf8mb4 COLLATE=utf8mb4_unicode_ci COMMENT='令牌存储配置关联表';
```

- [ ] **Step 2: 在数据库执行，验证**

```sql
SHOW TABLES LIKE 's_token%';
-- 期望: s_token, s_token_storage
```

- [ ] **Step 3: 配置 multipart 大小**

在 `application-dev.yml` 的 `spring:` 节点下添加：

```yaml
  servlet:
    multipart:
      max-file-size: 500MB
      max-request-size: 500MB
```

---

## Task 2: Bean 层

**Files:**
- Create: `fs-bean/src/main/java/com/xinyirun/fs/bean/entity/fs/STokenEntity.java`
- Create: `fs-bean/src/main/java/com/xinyirun/fs/bean/entity/fs/STokenStorageEntity.java`
- Create: `fs-bean/src/main/java/com/xinyirun/fs/bean/vo/fs/STokenVo.java`
- Create: `fs-bean/src/main/java/com/xinyirun/fs/bean/vo/fs/UploadResultVo.java`

- [ ] **Step 1: 创建 STokenEntity.java**

```java
package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.*;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.experimental.Accessors;
import java.io.Serializable;
import java.time.LocalDateTime;

@Data
@EqualsAndHashCode(callSuper = false)
@Accessors(chain = true)
@TableName("s_token")
public class STokenEntity implements Serializable {
    private static final long serialVersionUID = 1L;

    @TableId(value = "id", type = IdType.INPUT)
    private String id;
    @TableField("name")
    private String name;
    @TableField("secret_key")
    private String secret_key;
    @TableField("status")
    private Integer status;
    @TableField("strategy")
    private String strategy;
    @TableField("owner_user_id")
    private String owner_user_id;
    @TableField("expire_time")
    private LocalDateTime expire_time;
    @TableField("allow_ips")
    private String allow_ips;
    @TableField("quota")
    private Integer quota;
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

- [ ] **Step 2: 创建 STokenStorageEntity.java**

```java
package com.xinyirun.fs.bean.entity.fs;

import com.baomidou.mybatisplus.annotation.TableField;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;
import lombok.EqualsAndHashCode;
import java.io.Serializable;

@Data
@EqualsAndHashCode(callSuper = false)
@TableName("s_token_storage")
public class STokenStorageEntity implements Serializable {
    private static final long serialVersionUID = 1L;
    @TableField("token_id")
    private String token_id;
    @TableField("setting_id")
    private String setting_id;
    @TableField("weight")
    private Integer weight;
}
```

- [ ] **Step 3: 创建 STokenVo.java**

```java
package com.xinyirun.fs.bean.vo.fs;

import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import io.swagger.v3.oas.annotations.media.Schema;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;
import java.io.Serializable;
import java.time.LocalDateTime;
import java.util.List;

@Data
@NoArgsConstructor
@Schema(name = "令牌管理", description = "令牌管理")
@EqualsAndHashCode(callSuper = false)
public class STokenVo implements Serializable {
    private static final long serialVersionUID = 1L;

    private String id;
    private String name;
    private String secret_key;   // 列表查询时后端已脱敏
    private Integer status;      // 1:启用 0:禁用
    private String strategy;     // weight / failover
    private String owner_user_id;
    private LocalDateTime expire_time;
    private String allow_ips;
    private Integer quota;       // 0=不限制
    private Integer used_quota;
    private String remark;
    private LocalDateTime c_time;
    private LocalDateTime u_time;
    private List<TokenStorageItem> storages;

    @Data
    public static class TokenStorageItem {
        private String setting_id;
        private Integer weight;
        private Boolean setting_enabled;   // failover 策略需要
        private String platform_name;
        private String platform_identifier;
        private String remark;
    }

    private PageCondition pageCondition;
}
```

- [ ] **Step 4: 创建 UploadResultVo.java**

```java
package com.xinyirun.fs.bean.vo.fs;

import lombok.Data;
import java.io.Serializable;

@Data
public class UploadResultVo implements Serializable {
    private static final long serialVersionUID = 1L;
    private String fileId;
    private String fileName;
    private Long fileSize;
    private String objectKey;
}
```

---

## Task 3: Core 层 — Mapper

**Files:**
- Create: `fs-core/src/main/java/com/xinyirun/fs/core/mapper/fs/STokenMapper.java`
- Create: `fs-core/src/main/java/com/xinyirun/fs/core/mapper/fs/STokenStorageMapper.java`

注：`MybatisPlusConfig.java` 已有 `@MapperScan("com.xinyirun.fs.core.mapper")`，无需修改扫描配置。

- [ ] **Step 1: 创建 STokenMapper.java**

```java
package com.xinyirun.fs.core.mapper.fs;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface STokenMapper extends BaseMapper<STokenEntity> {

    String common_select = "SELECT t.* FROM s_token t WHERE t.deleted = 0 ";

    @Select(common_select + "AND t.owner_user_id = #{p1} ORDER BY t.c_time DESC")
    List<STokenVo> selectByUserId(@Param("p1") String userId);

    @Select(common_select + "AND t.id = #{p1}")
    STokenVo selectById_(@Param("p1") String id);

    @Select(common_select + "AND t.secret_key = #{p1} AND t.status = 1")
    STokenEntity selectBySecretKey(@Param("p1") String secretKey);

    @Select("<script>"
          + "SELECT t.* FROM s_token t WHERE t.deleted = 0 "
          + "AND t.owner_user_id = #{p1.owner_user_id} "
          + "<if test=\"p1.name != null and p1.name != ''\">AND t.name LIKE CONCAT('%', #{p1.name}, '%') </if>"
          + "ORDER BY t.c_time DESC"
          + "</script>")
    IPage<STokenVo> selectPage(Page page, @Param("p1") STokenVo searchCondition);
}
```

- [ ] **Step 2: 创建 STokenStorageMapper.java**

```java
package com.xinyirun.fs.core.mapper.fs;

import com.xinyirun.fs.bean.entity.fs.STokenStorageEntity;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.apache.ibatis.annotations.Delete;
import org.apache.ibatis.annotations.Insert;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;
import org.springframework.stereotype.Repository;
import java.util.List;

@Repository
public interface STokenStorageMapper {

    @Insert("INSERT INTO s_token_storage(token_id, setting_id, weight) VALUES(#{token_id}, #{setting_id}, #{weight})")
    int insert(STokenStorageEntity entity);

    @Delete("DELETE FROM s_token_storage WHERE token_id = #{tokenId}")
    int deleteByTokenId(@Param("tokenId") String tokenId);

    @Select("SELECT ts.token_id, ts.setting_id, ts.weight, ss.remark, ss.enabled AS setting_enabled, "
          + "sp.name AS platform_name, sp.identifier AS platform_identifier "
          + "FROM s_token_storage ts "
          + "LEFT JOIN s_storage_setting ss ON ts.setting_id = ss.id AND ss.deleted = 0 "
          + "LEFT JOIN s_storage_platform sp ON ss.platform_identifier = sp.identifier "
          + "WHERE ts.token_id = #{p1}")
    List<STokenVo.TokenStorageItem> selectByTokenId(@Param("p1") String tokenId);
}
```

---


## Task 4: Core 层 — Service

**Files:**
- Create: 
- Create: 

- [ ] **Step 1: 创建 ISTokenManageService.java**

```java
package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.ao.result.delete.DeleteResultAo;
import com.xinyirun.fs.common.ao.result.insert.InsertResultAo;
import com.xinyirun.fs.common.ao.result.update.UpdateResultAo;
import com.xinyirun.fs.framework.base.service.IBaseService;
import java.util.List;

public interface ISTokenManageService extends IBaseService<STokenEntity> {
    IPage<STokenVo> selectPage(STokenVo searchCondition);
    STokenVo selectById_(String id);
    List<STokenVo> selectByUserId(String userId);
    InsertResultAo<STokenVo> insert(STokenVo vo);
    UpdateResultAo<Integer> update(STokenVo vo);
    DeleteResultAo<Integer> deleteById_(String id);
    UpdateResultAo<Integer> toggleStatus(String id, Integer status);
    UpdateResultAo<String> resetSecretKey(String id);
    STokenVo validateAndConsume(String secretKey, String clientIp);
    SStorageSettingVo selectStorage(STokenVo token);
}
```

- [ ] **Step 2: 创建 STokenManageServiceImpl.java**

Key implementation notes:
- Extends `ServiceImpl<STokenMapper, STokenEntity>`
- `insert()`: manually set `deleted=false`, `status=1`, generate `secret_key`, batch insert storages
- `update()`: select-then-update pattern, rebuild storages (delete+insert), clear Redis cache
- `deleteById_()`: clear Redis cache first, then logical delete, then physical delete storages
- `toggleStatus()`: update status, clear Redis cache
- `resetSecretKey()`: clear old key cache first, then update DB with new key
- `validateAndConsume()`: Redis cache → DB fallback → status check → expire check → IP check → Lua quota
- `selectStorage()`: filter enabled storages, weight random or failover by weight ascending

```java
package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.entity.fs.STokenStorageEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.ao.result.delete.DeleteResultAo;
import com.xinyirun.fs.common.ao.result.insert.InsertResultAo;
import com.xinyirun.fs.common.ao.result.update.UpdateResultAo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.STokenMapper;
import com.xinyirun.fs.core.mapper.fs.STokenStorageMapper;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.data.redis.core.script.DefaultRedisScript;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.time.LocalDateTime;
import java.util.*;
import java.util.concurrent.TimeUnit;
import java.util.stream.Collectors;

@Service
public class STokenManageServiceImpl extends ServiceImpl<STokenMapper, STokenEntity>
        implements ISTokenManageService {

    @Autowired private STokenMapper mapper;
    @Autowired private STokenStorageMapper tokenStorageMapper;
    @Autowired private StringRedisTemplate redisTemplate;
    @Autowired private SStorageSettingServiceImpl storageSettingService;
    @Autowired private ObjectMapper objectMapper;

    private static final String TOKEN_META_PREFIX = "fs:token:meta:";
    private static final String TOKEN_QUOTA_PREFIX = "fs:token:quota:";
    private static final long TOKEN_META_TTL = 5 * 60L;

    @Override
    public IPage<STokenVo> selectPage(STokenVo searchCondition) {
        Page<STokenVo> page = new Page<>(
            searchCondition.getPageCondition().getPageNum(),
            searchCondition.getPageCondition().getPageSize());
        IPage<STokenVo> result = mapper.selectPage(page, searchCondition);
        result.getRecords().forEach(vo -> vo.setSecret_key(maskSecretKey(vo.getSecret_key())));
        return result;
    }

    @Override
    public STokenVo selectById_(String id) {
        STokenVo vo = mapper.selectById_(id);
        if (vo != null) {
            vo.setStorages(tokenStorageMapper.selectByTokenId(id));
            vo.setSecret_key(maskSecretKey(vo.getSecret_key()));
        }
        return vo;
    }

    @Override
    public List<STokenVo> selectByUserId(String userId) {
        List<STokenVo> list = mapper.selectByUserId(userId);
        list.forEach(vo -> vo.setSecret_key(maskSecretKey(vo.getSecret_key())));
        return list;
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public InsertResultAo<STokenVo> insert(STokenVo vo) {
        STokenEntity entity = new STokenEntity();
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setDeleted(false);   // MyBatisAutoFillHandel 不填 deleted，必须手动设置
        entity.setStatus(1);
        entity.setName(vo.getName());
        entity.setStrategy(vo.getStrategy() != null ? vo.getStrategy() : "weight");
        entity.setOwner_user_id(vo.getOwner_user_id());
        entity.setExpire_time(vo.getExpire_time());
        entity.setAllow_ips(vo.getAllow_ips());
        entity.setQuota(vo.getQuota() != null ? vo.getQuota() : 0);
        entity.setUsed_quota(0);
        entity.setRemark(vo.getRemark());
        entity.setSecret_key(generateSecretKey());
        mapper.insert(entity);

        if (vo.getStorages() != null) {
            for (STokenVo.TokenStorageItem item : vo.getStorages()) {
                STokenStorageEntity ts = new STokenStorageEntity();
                ts.setToken_id(entity.getId());
                ts.setSetting_id(item.getSetting_id());
                ts.setWeight(item.getWeight() != null ? item.getWeight() : 1);
                tokenStorageMapper.insert(ts);
            }
        }

        STokenVo result = new STokenVo();
        BeanUtilsSupport.copyProperties(entity, result);
        // 新建时返回明文 secret_key
        return com.xinyirun.fs.common.ao.result.insert.InsertResultUtil.OK(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> update(STokenVo vo) {
        STokenEntity entity = mapper.selectById(vo.getId());
        entity.setName(vo.getName());
        entity.setStrategy(vo.getStrategy());
        entity.setExpire_time(vo.getExpire_time());
        entity.setAllow_ips(vo.getAllow_ips());
        entity.setQuota(vo.getQuota());
        entity.setRemark(vo.getRemark());
        mapper.updateById(entity);
        tokenStorageMapper.deleteByTokenId(vo.getId());
        if (vo.getStorages() != null) {
            for (STokenVo.TokenStorageItem item : vo.getStorages()) {
                STokenStorageEntity ts = new STokenStorageEntity();
                ts.setToken_id(vo.getId());
                ts.setSetting_id(item.getSetting_id());
                ts.setWeight(item.getWeight() != null ? item.getWeight() : 1);
                tokenStorageMapper.insert(ts);
            }
        }
        redisTemplate.delete(TOKEN_META_PREFIX + entity.getSecret_key());
        return com.xinyirun.fs.common.ao.result.update.UpdateResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteResultAo<Integer> deleteById_(String id) {
        STokenEntity entity = mapper.selectById(id);
        redisTemplate.delete(TOKEN_META_PREFIX + entity.getSecret_key());
        entity.setDeleted(true);
        mapper.updateById(entity);
        tokenStorageMapper.deleteByTokenId(id);
        return com.xinyirun.fs.common.ao.result.delete.DeleteResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> toggleStatus(String id, Integer status) {
        STokenEntity entity = mapper.selectById(id);
        entity.setStatus(status);
        mapper.updateById(entity);
        redisTemplate.delete(TOKEN_META_PREFIX + entity.getSecret_key());
        return com.xinyirun.fs.common.ao.result.update.UpdateResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<String> resetSecretKey(String id) {
        STokenEntity entity = mapper.selectById(id);
        String oldKey = entity.getSecret_key();
        String newKey = generateSecretKey();
        redisTemplate.delete(TOKEN_META_PREFIX + oldKey);
        entity.setSecret_key(newKey);
        mapper.updateById(entity);
        return com.xinyirun.fs.common.ao.result.update.UpdateResultUtil.OK(newKey);
    }

    @Override
    public STokenVo validateAndConsume(String secretKey, String clientIp) {
        String cacheKey = TOKEN_META_PREFIX + secretKey;
        STokenVo token = null;

        String cached = redisTemplate.opsForValue().get(cacheKey);
        if (cached != null) {
            try { token = objectMapper.readValue(cached, STokenVo.class); } catch (Exception ignored) {}
        }

        if (token == null) {
            STokenEntity entity = mapper.selectBySecretKey(secretKey);
            if (entity == null) return null;
            token = new STokenVo();
            BeanUtilsSupport.copyProperties(entity, token);
            token.setStorages(tokenStorageMapper.selectByTokenId(entity.getId()));
            try {
                redisTemplate.opsForValue().set(cacheKey,
                    objectMapper.writeValueAsString(token), TOKEN_META_TTL, TimeUnit.SECONDS);
            } catch (Exception ignored) {}
        }

        if (token.getStatus() == null || token.getStatus() != 1) return null;

        if (token.getExpire_time() != null && LocalDateTime.now().isAfter(token.getExpire_time())) {
            throw new com.xinyirun.fs.common.exception.BizException(
                com.xinyirun.fs.common.enums.result.ApiResultEnum.TOKEN_EXPIRED);
        }

        if (token.getAllow_ips() != null && !token.getAllow_ips().isBlank()) {
            boolean allowed = Arrays.stream(token.getAllow_ips().split("[\\r\\n]+"))
                .map(String::trim).filter(s -> !s.isEmpty()).anyMatch(ip -> ip.equals(clientIp));
            if (!allowed) throw new com.xinyirun.fs.common.exception.BizException(
                com.xinyirun.fs.common.enums.result.ApiResultEnum.TOKEN_IP_FORBIDDEN);
        }

        if (token.getQuota() != null && token.getQuota() > 0) {
            String quotaKey = TOKEN_QUOTA_PREFIX + token.getId();
            String lua = "local cur = redis.call('INCR', KEYS[1])\n"
                + "if tonumber(ARGV[1]) > 0 and cur > tonumber(ARGV[1]) then\n"
                + "  redis.call('DECR', KEYS[1])\n  return -1\nend\nreturn cur";
            DefaultRedisScript<Long> script = new DefaultRedisScript<>(lua, Long.class);
            Long r = redisTemplate.execute(script,
                Collections.singletonList(quotaKey), String.valueOf(token.getQuota()));
            if (r != null && r == -1L) throw new com.xinyirun.fs.common.exception.BizException(
                com.xinyirun.fs.common.enums.result.ApiResultEnum.TOKEN_QUOTA_EXCEEDED);
        }

        return token;
    }

    @Override
    public SStorageSettingVo selectStorage(STokenVo token) {
        if (token.getStorages() == null || token.getStorages().isEmpty()) return null;
        List<STokenVo.TokenStorageItem> available = token.getStorages().stream()
            .filter(s -> Boolean.TRUE.equals(s.getSetting_enabled()))
            .collect(Collectors.toList());
        if (available.isEmpty()) return null;

        String settingId;
        if ("failover".equals(token.getStrategy())) {
            available.sort(Comparator.comparingInt(STokenVo.TokenStorageItem::getWeight));
            settingId = available.get(0).getSetting_id();
        } else {
            int total = available.stream().mapToInt(STokenVo.TokenStorageItem::getWeight).sum();
            int rand = new Random().nextInt(total);
            int cum = 0;
            settingId = available.get(available.size() - 1).getSetting_id();
            for (STokenVo.TokenStorageItem item : available) {
                cum += item.getWeight();
                if (rand < cum) { settingId = item.getSetting_id(); break; }
            }
        }
        return storageSettingService.selectById_(settingId);
    }

    private String generateSecretKey() {
        return "sk-" + UUID.randomUUID().toString().replace("-", "")
             + UUID.randomUUID().toString().replace("-", "");
    }

    private String maskSecretKey(String key) {
        if (key == null || key.length() <= 8) return "****";
        return key.substring(0, 8) + "****" + key.substring(key.length() - 4);
    }
}
```

---

## Task 5: 安全层

**Files:**
- Create: `fs-security/src/main/java/com/xinyirun/fs/security/token/open/BearerTokenAuthentication.java`
- Create: `fs-security/src/main/java/com/xinyirun/fs/security/token/open/BearerTokenAuthenticationFilter.java`
- Create: `fs-security/src/main/java/com/xinyirun/fs/security/token/open/BearerTokenAuthenticationProvider.java`
- Modify: `fs-security/src/main/java/com/xinyirun/fs/security/config/FsSecurityConfig.java`
- Modify: `fs-common/src/main/java/com/xinyirun/fs/common/enums/result/ApiResultEnum.java`

- [ ] **Step 1: 创建 BearerTokenAuthentication.java**

```java
package com.xinyirun.fs.security.token.open;

import com.xinyirun.fs.bean.vo.fs.STokenVo;
import org.springframework.security.authentication.AbstractAuthenticationToken;
import java.util.Collections;

public class BearerTokenAuthentication extends AbstractAuthenticationToken {

    private final String rawToken;
    private STokenVo principal;

    /** 未认证时使用（Filter 阶段） */
    public BearerTokenAuthentication(String rawToken) {
        super(Collections.emptyList());
        this.rawToken = rawToken;
        setAuthenticated(false);
    }

    /** 认证成功后使用（Provider 阶段） */
    public BearerTokenAuthentication(STokenVo principal, String rawToken) {
        super(Collections.emptyList());
        this.principal = principal;
        this.rawToken = rawToken;
        setAuthenticated(true);
    }

    @Override
    public Object getCredentials() { return rawToken; }

    @Override
    public Object getPrincipal() { return principal; }

    public String getRawToken() { return rawToken; }
}
```

- [ ] **Step 2: 创建 BearerTokenAuthenticationFilter.java**

```java
package com.xinyirun.fs.security.token.open;

import org.springframework.security.authentication.AuthenticationManager;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.util.StringUtils;
import org.springframework.web.filter.OncePerRequestFilter;
import javax.servlet.FilterChain;
import javax.servlet.ServletException;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.io.IOException;

public class BearerTokenAuthenticationFilter extends OncePerRequestFilter {

    private final AuthenticationManager authenticationManager;

    public BearerTokenAuthenticationFilter(AuthenticationManager authenticationManager) {
        this.authenticationManager = authenticationManager;
    }

    @Override
    protected void doFilterInternal(HttpServletRequest request,
                                    HttpServletResponse response,
                                    FilterChain filterChain)
            throws ServletException, IOException {

        String token = extractToken(request);
        if (!StringUtils.hasText(token)) {
            // 无 token，后续 authorizeHttpRequests 会拒绝
            filterChain.doFilter(request, response);
            return;
        }

        try {
            BearerTokenAuthentication authRequest = new BearerTokenAuthentication(token);
            Authentication authResult = authenticationManager.authenticate(authRequest);
            SecurityContextHolder.getContext().setAuthentication(authResult);
        } catch (AuthenticationException ex) {
            SecurityContextHolder.clearContext();
            // 写入统一 JSON 错误响应
            response.setStatus(HttpServletResponse.SC_OK);
            response.setContentType("application/json;charset=UTF-8");
            response.getWriter().write(buildErrorJson(ex));
            return;
        }

        filterChain.doFilter(request, response);
    }

    private String extractToken(HttpServletRequest request) {
        String header = request.getHeader("Authorization");
        if (StringUtils.hasText(header) && header.startsWith("Bearer ")) {
            return header.substring(7).trim();
        }
        return null;
    }

    private String buildErrorJson(AuthenticationException ex) {
        // 与现有 ApiJsonResultAo 格式保持一致
        String msg = ex.getMessage() != null ? ex.getMessage() : "令牌无效";
        return "{\"code\":4011,\"msg\":\"" + msg + "\",\"data\":null}";
    }
}
```

- [ ] **Step 3: 创建 BearerTokenAuthenticationProvider.java**

```java
package com.xinyirun.fs.security.token.open;

import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import org.springframework.security.authentication.AuthenticationProvider;
import org.springframework.security.authentication.BadCredentialsException;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.AuthenticationException;
import org.springframework.web.context.request.RequestContextHolder;
import org.springframework.web.context.request.ServletRequestAttributes;
import javax.servlet.http.HttpServletRequest;

public class BearerTokenAuthenticationProvider implements AuthenticationProvider {

    private final ISTokenManageService tokenManageService;

    public BearerTokenAuthenticationProvider(ISTokenManageService tokenManageService) {
        this.tokenManageService = tokenManageService;
    }

    @Override
    public Authentication authenticate(Authentication authentication) throws AuthenticationException {
        BearerTokenAuthentication auth = (BearerTokenAuthentication) authentication;
        String secretKey = auth.getRawToken();

        String clientIp = getClientIp();
        STokenVo token;
        try {
            token = tokenManageService.validateAndConsume(secretKey, clientIp);
        } catch (com.xinyirun.fs.common.exception.BizException ex) {
            throw new BadCredentialsException(ex.getMessage(), ex);
        }

        if (token == null) {
            throw new BadCredentialsException("令牌无效或已禁用");
        }

        return new BearerTokenAuthentication(token, secretKey);
    }

    @Override
    public boolean supports(Class<?> authentication) {
        return BearerTokenAuthentication.class.isAssignableFrom(authentication);
    }

    private String getClientIp() {
        try {
            ServletRequestAttributes attrs =
                (ServletRequestAttributes) RequestContextHolder.getRequestAttributes();
            if (attrs == null) return "unknown";
            HttpServletRequest request = attrs.getRequest();
            String ip = request.getHeader("X-Forwarded-For");
            if (ip != null && !ip.isBlank() && !"unknown".equalsIgnoreCase(ip)) {
                return ip.split(",")[0].trim();
            }
            return request.getRemoteAddr();
        } catch (Exception e) {
            return "unknown";
        }
    }
}
```

- [ ] **Step 4: 修改 FsSecurityConfig.java**

在 `FsSecurityConfig` 中：

1. 将 `staticResourceFilterChain` 的 `@Order(2)` 改为 `@Order(3)`，并在 `securityMatcher` 中新增 `/token` 和 `/token/**`
2. 将 `apiTokenFilterChain` 的 `@Order(3)` 改为 `@Order(4)`
3. 新增 `openApiFilterChain` 方法（`@Order(2)`）：

```java
@Bean
@Order(2)
public SecurityFilterChain openApiFilterChain(HttpSecurity http) throws Exception {
    ISTokenManageService tokenManageService =
        applicationContext.getBean(ISTokenManageService.class);
    BearerTokenAuthenticationProvider provider =
        new BearerTokenAuthenticationProvider(tokenManageService);
    ProviderManager authManager = new ProviderManager(Collections.singletonList(provider));

    http
        .requestMatcher(new AntPathRequestMatcher("/api/open/**"))
        .addFilterBefore(new BearerTokenAuthenticationFilter(authManager),
            BasicAuthenticationFilter.class)
        .authorizeRequests(auth -> auth.anyRequest().authenticated())
        .csrf().disable()
        .sessionManagement()
            .sessionCreationPolicy(SessionCreationPolicy.STATELESS);
    return http.build();
}
```

注：`FsSecurityConfig` 需注入 `ApplicationContext` 以获取 `ISTokenManageService`（避免循环依赖）。

- [ ] **Step 5: 新增错误码到 ApiResultEnum.java**

在 `ApiResultEnum` 枚举末尾（现有最后一个枚举值后）追加：

```java
TOKEN_MISSING(4010, "未提供令牌"),
TOKEN_INVALID(4011, "令牌无效或已禁用"),
TOKEN_EXPIRED(4012, "令牌已过期"),
TOKEN_IP_FORBIDDEN(4013, "IP不在白名单"),
TOKEN_QUOTA_EXCEEDED(4014, "调用次数已达上限"),
NO_AVAILABLE_STORAGE(4015, "无可用存储配置"),
```

---

## Task 6: Controller 层

**Files:**
- Create: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/fs/FsTokenController.java`
- Create: `fs-api-controller/src/main/java/com/xinyirun/fs/api/controller/fs/FsOpenUploadController.java`

- [ ] **Step 1: 创建 FsTokenController.java**

```java
package com.xinyirun.fs.api.controller.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.ao.result.delete.DeleteResultAo;
import com.xinyirun.fs.common.ao.result.insert.InsertResultAo;
import com.xinyirun.fs.common.ao.result.update.UpdateResultAo;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.framework.base.controller.v1.SystemBaseController;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/v1/fs/token")
@Tag(name = "令牌管理")
public class FsTokenController extends SystemBaseController {

    @Autowired
    private ISTokenManageService tokenManageService;

    @GetMapping("/list")
    @Operation(summary = "分页查询令牌列表")
    public Object list(STokenVo searchCondition) {
        // 注入当前登录用户 ID
        searchCondition.setOwner_user_id(getLoginUserId());
        IPage<STokenVo> page = tokenManageService.selectPage(searchCondition);
        return getApiJsonResult(page);
    }

    @GetMapping("/{id}")
    @Operation(summary = "查询令牌详情（含关联存储）")
    public Object detail(@PathVariable String id) {
        return getApiJsonResult(tokenManageService.selectById_(id));
    }

    @PostMapping
    @Operation(summary = "新建令牌")
    public Object insert(@RequestBody STokenVo vo) {
        vo.setOwner_user_id(getLoginUserId());
        InsertResultAo<STokenVo> result = tokenManageService.insert(vo);
        return getApiJsonResult(result);
    }

    @PutMapping
    @Operation(summary = "编辑令牌")
    public Object update(@RequestBody STokenVo vo) {
        UpdateResultAo<Integer> result = tokenManageService.update(vo);
        return getApiJsonResult(result);
    }

    @DeleteMapping("/{id}")
    @Operation(summary = "删除令牌")
    public Object delete(@PathVariable String id) {
        DeleteResultAo<Integer> result = tokenManageService.deleteById_(id);
        return getApiJsonResult(result);
    }

    @PostMapping("/{id}/reset")
    @Operation(summary = "重置密钥")
    public Object resetSecretKey(@PathVariable String id) {
        UpdateResultAo<String> result = tokenManageService.resetSecretKey(id);
        return getApiJsonResult(result);
    }

    @PostMapping("/{id}/toggle")
    @Operation(summary = "启用/禁用令牌")
    public Object toggle(@PathVariable String id, @RequestParam Integer status) {
        UpdateResultAo<Integer> result = tokenManageService.toggleStatus(id, status);
        return getApiJsonResult(result);
    }
}
```

注：`getLoginUserId()` 参考 `SystemBaseController` 中现有的 `getLoginUser()` 方法获取当前用户 ID。

- [ ] **Step 2: 创建 FsOpenUploadController.java**

```java
package com.xinyirun.fs.api.controller.fs;

import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.bean.vo.fs.UploadResultVo;
import com.xinyirun.fs.common.ao.result.ApiJsonResultAo;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.filemanager.service.FileManagerService;
import com.xinyirun.fs.security.token.open.BearerTokenAuthentication;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.tags.Tag;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;
import javax.servlet.http.HttpServletRequest;
import java.time.LocalDateTime;
import java.util.UUID;

@RestController
@RequestMapping("/api/open")
@Tag(name = "开放上传接口")
public class FsOpenUploadController {

    @Autowired
    private ISTokenManageService tokenManageService;

    @Autowired
    private FileManagerService fileManagerService;

    @Autowired
    private SDiskfileMapper diskfileMapper;

    @PostMapping(value = "/upload", consumes = MediaType.MULTIPART_FORM_DATA_VALUE)
    @Operation(summary = "外部系统上传文件（Bearer Token 认证）")
    public ApiJsonResultAo<UploadResultVo> upload(
            @RequestParam("file") MultipartFile file,
            @RequestParam(value = "path", required = false, defaultValue = "") String path,
            HttpServletRequest request) {

        // 1. 从 SecurityContext 取已认证令牌（BearerTokenAuthenticationProvider 已完成校验）
        BearerTokenAuthentication auth =
            (BearerTokenAuthentication) SecurityContextHolder.getContext().getAuthentication();
        STokenVo token = (STokenVo) auth.getPrincipal();

        // 2. 选择存储配置
        SStorageSettingVo storageSetting = tokenManageService.selectStorage(token);
        if (storageSetting == null) {
            return com.xinyirun.fs.common.ao.result.ApiResultUtil.error(
                com.xinyirun.fs.common.enums.result.ApiResultEnum.NO_AVAILABLE_STORAGE);
        }

        // 3. 上传文件到对应存储
        String originalName = file.getOriginalFilename();
        String fileId = UUID.randomUUID().toString().replace("-", "");
        String objectKey;
        try {
            objectKey = fileManagerService.upload(file, storageSetting, path);
        } catch (Exception e) {
            return com.xinyirun.fs.common.ao.result.ApiResultUtil.error("文件上传失败: " + e.getMessage());
        }

        // 4. 写入 s_diskfile，归属令牌所有者
        SDiskfileEntity diskfile = new SDiskfileEntity();
        diskfile.setId(fileId);
        diskfile.setFile_name(originalName);
        diskfile.setFile_size(file.getSize());
        diskfile.setObject_key(objectKey);
        diskfile.setUser_id(token.getOwner_user_id());
        diskfile.setStorage_setting_id(storageSetting.getId());
        diskfile.setDeleted(false);
        diskfile.setC_time(LocalDateTime.now());
        diskfile.setU_time(LocalDateTime.now());
        diskfileMapper.insert(diskfile);

        // 5. 返回结果
        UploadResultVo result = new UploadResultVo();
        result.setFileId(fileId);
        result.setFileName(originalName);
        result.setFileSize(file.getSize());
        result.setObjectKey(objectKey);
        return com.xinyirun.fs.common.ao.result.ApiResultUtil.OK(result);
    }
}
```

注：`FileManagerService.upload()` 方法签名需参考 `fs-filemanager` 模块现有实现，确认参数类型后调整。

---

## Task 7: 移除存储配置互斥限制

**Files:**
- Modify: `fs-core/src/main/java/com/xinyirun/fs/core/serviceimpl/fs/SStorageSettingServiceImpl.java`

- [ ] **Step 1: 找到 toggleEnabled 方法，移除禁用其他配置的逻辑**

在 `SStorageSettingServiceImpl.java` 中找到 `toggleEnabled` 方法，删除类似以下的互斥逻辑：

```java
// 删除这段（禁用其他已启用配置）：
if (status == 1) {
    // 禁用其他已启用的配置
    mapper.disableOthers(entity.getId());
    // 或类似的 UPDATE s_storage_setting SET enabled=0 WHERE id != #{id}
}
```

保留：只更新当前配置的 `enabled` 状态。

---

## Task 8: 前端

**Files:**
- Create: `fs-web/src/types/token.ts`
- Create: `fs-web/src/api/token.ts`
- Create: `fs-web/src/pages/token/index.tsx`
- Create: `fs-web/src/pages/token/components/TokenCard.tsx`
- Create: `fs-web/src/pages/token/components/CreateTokenDialog.tsx`
- Create: `fs-web/src/pages/token/components/EditTokenDialog.tsx`
- Modify: `fs-web/src/router/index.tsx`
- Modify: `fs-web/src/components/layout/data/sidebar-data.ts`

- [ ] **Step 1: 创建 types/token.ts**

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
  storages?: TokenStorageItem[]
  c_time: string
  u_time: string
}

export interface TokenStorageItem {
  setting_id: string
  weight: number
  setting_enabled?: boolean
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

export interface UpdateTokenParams extends CreateTokenParams {
  id: string
}
```

- [ ] **Step 2: 创建 api/token.ts**

参考 `fs-web/src/api/storage.ts` 的模式：

```typescript
import request from '@/utils/request'
import type { Token, CreateTokenParams, UpdateTokenParams } from '@/types/token'

const BASE = '/api/v1/fs/token'

export const tokenApi = {
  list: (params: { pageNum: number; pageSize: number; name?: string }) =>
    request.get(`${BASE}/list`, { params }),

  detail: (id: string) =>
    request.get(`${BASE}/${id}`),

  create: (data: CreateTokenParams) =>
    request.post(BASE, data),

  update: (data: UpdateTokenParams) =>
    request.put(BASE, data),

  delete: (id: string) =>
    request.delete(`${BASE}/${id}`),

  resetKey: (id: string) =>
    request.post(`${BASE}/${id}/reset`),

  toggle: (id: string, status: number) =>
    request.post(`${BASE}/${id}/toggle`, null, { params: { status } }),
}
```

- [ ] **Step 3: 创建 pages/token/index.tsx**

参考 `fs-web/src/pages/storage/index.tsx` 的结构：

```tsx
import { useQuery, useMutation, useQueryClient } from '@tanstack/react-query'
import { tokenApi } from '@/api/token'
import TokenCard from './components/TokenCard'
import CreateTokenDialog from './components/CreateTokenDialog'
import { useState } from 'react'
import { Button } from '@/components/ui/button'

export default function TokenPage() {
  const queryClient = useQueryClient()
  const [createOpen, setCreateOpen] = useState(false)

  const { data, isLoading } = useQuery({
    queryKey: ['tokens'],
    queryFn: () => tokenApi.list({ pageNum: 1, pageSize: 50 }),
  })

  const deleteMutation = useMutation({
    mutationFn: tokenApi.delete,
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['tokens'] }),
  })

  const toggleMutation = useMutation({
    mutationFn: ({ id, status }: { id: string; status: number }) =>
      tokenApi.toggle(id, status),
    onSuccess: () => queryClient.invalidateQueries({ queryKey: ['tokens'] }),
  })

  const tokens = data?.data?.records ?? []

  return (
    <div className="p-6">
      <div className="flex items-center justify-between mb-6">
        <h1 className="text-2xl font-semibold">令牌管理</h1>
        <Button onClick={() => setCreateOpen(true)}>新建令牌</Button>
      </div>

      {isLoading ? (
        <div>加载中...</div>
      ) : (
        <div className="grid grid-cols-1 md:grid-cols-2 lg:grid-cols-3 gap-4">
          {tokens.map((token) => (
            <TokenCard
              key={token.id}
              token={token}
              onDelete={() => deleteMutation.mutate(token.id)}
              onToggle={(status) => toggleMutation.mutate({ id: token.id, status })}
              onRefresh={() => queryClient.invalidateQueries({ queryKey: ['tokens'] })}
            />
          ))}
        </div>
      )}

      <CreateTokenDialog
        open={createOpen}
        onOpenChange={setCreateOpen}
        onSuccess={() => queryClient.invalidateQueries({ queryKey: ['tokens'] })}
      />
    </div>
  )
}
```

- [ ] **Step 4: 创建 TokenCard.tsx**

参考 `StorageSettingCard.tsx` 的结构，展示：令牌名称、脱敏密钥、策略、状态开关、过期时间、配额使用情况、操作按钮（编辑、重置密钥、删除）。

关键点：
- 重置密钥后弹出对话框展示明文新密钥（一次性展示，提示用户保存）
- 状态 toggle 直接调用 `onToggle`，无需确认弹窗

- [ ] **Step 5: 创建 CreateTokenDialog.tsx**

表单字段：
- 令牌名称（必填）
- 存储策略（weight / failover，单选）
- 关联存储配置（多选，每个可设置权重 1-100）
- 过期时间（可选，日期时间选择器，空=永不过期）
- IP 白名单（可选，textarea，换行分隔）
- 调用配额（可选，数字，0=不限制）
- 备注（可选）

提交成功后：弹出对话框展示明文 `secret_key`，提示"请立即保存，此后将不再显示完整密钥"。

- [ ] **Step 6: 创建 EditTokenDialog.tsx**

与 CreateTokenDialog 相同字段，但不含密钥（密钥通过"重置密钥"单独操作）。

- [ ] **Step 7: 修改 router/index.tsx**

在路由配置中新增 `/token` 路由，参考 `/storage` 路由写法：

```tsx
{
  path: '/token',
  element: (
    <LayoutWrapper>
      <TokenPage />
    </LayoutWrapper>
  ),
},
```

- [ ] **Step 8: 修改 sidebar-data.ts**

在"云存储配置"导航项后新增"令牌管理"：

```typescript
{
  title: '令牌管理',
  url: '/token',
  icon: KeyRound,  // 从 lucide-react 导入
},
```

---

## Task 9: Redis 配额同步 Quartz Job

**Files:**
- Create: `fs-quartz/src/main/java/com/xinyirun/fs/quartz/job/TokenQuotaSyncJob.java`

- [ ] **Step 1: 创建 TokenQuotaSyncJob.java**

```java
package com.xinyirun.fs.quartz.job;

import com.xinyirun.fs.core.mapper.fs.STokenMapper;
import lombok.extern.slf4j.Slf4j;
import org.quartz.JobExecutionContext;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.scheduling.quartz.QuartzJobBean;
import org.springframework.stereotype.Component;
import java.util.Set;

@Slf4j
@Component
public class TokenQuotaSyncJob extends QuartzJobBean {

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private STokenMapper tokenMapper;

    private static final String QUOTA_KEY_PATTERN = "fs:token:quota:*";

    @Override
    protected void executeInternal(JobExecutionContext context) {
        try {
            Set<String> keys = redisTemplate.keys(QUOTA_KEY_PATTERN);
            if (keys == null || keys.isEmpty()) return;

            for (String key : keys) {
                // GETDEL 原子读取并删除，避免同步窗口内计数继续增加导致数据丢失
                String value = redisTemplate.opsForValue().getAndDelete(key);
                if (value == null) continue;

                int delta;
                try {
                    delta = Integer.parseInt(value);
                } catch (NumberFormatException e) {
                    log.warn("TokenQuotaSyncJob: invalid quota value for key {}: {}", key, value);
                    continue;
                }

                if (delta <= 0) continue;

                // key 格式: fs:token:quota:{tokenId}
                String tokenId = key.substring("fs:token:quota:".length());
                try {
                    tokenMapper.incrementUsedQuota(tokenId, delta);
                } catch (Exception e) {
                    log.error("TokenQuotaSyncJob: failed to sync quota for token {}", tokenId, e);
                }
            }
        } catch (Exception e) {
            log.error("TokenQuotaSyncJob execution failed", e);
        }
    }
}
```

- [ ] **Step 2: 在 STokenMapper 新增 incrementUsedQuota 方法**

```java
@Update("UPDATE s_token SET used_quota = used_quota + #{delta} WHERE id = #{tokenId}")
int incrementUsedQuota(@Param("tokenId") String tokenId, @Param("delta") int delta);
```

- [ ] **Step 3: 在 Quartz 配置中注册 Job（每分钟执行）**

参考现有 Quartz Job 注册方式（查看 `fs-quartz` 模块中现有 Job 的注册配置），新增：

```java
// Cron: 每分钟执行一次
@Bean
public JobDetail tokenQuotaSyncJobDetail() {
    return JobBuilder.newJob(TokenQuotaSyncJob.class)
        .withIdentity("tokenQuotaSyncJob")
        .storeDurably()
        .build();
}

@Bean
public Trigger tokenQuotaSyncTrigger(JobDetail tokenQuotaSyncJobDetail) {
    return TriggerBuilder.newTrigger()
        .forJob(tokenQuotaSyncJobDetail)
        .withIdentity("tokenQuotaSyncTrigger")
        .withSchedule(CronScheduleBuilder.cronSchedule("0 * * * * ?"))
        .build();
}
```

---

## 实施顺序总结

按以下顺序执行，每步完成后验证：

1. **Task 1** — 执行建表 SQL，修改 application-dev.yml
2. **Task 2** — 创建 Bean 层（Entity、Vo）
3. **Task 3** — 创建 Mapper 层
4. **Task 4** — 创建 Service 层（接口 + 实现）
5. **Task 5** — 创建安全层（Bearer Token 认证），修改 FsSecurityConfig，新增错误码
6. **Task 6** — 创建 Controller 层（内部管理 + 对外上传）
7. **Task 7** — 移除存储配置互斥限制
8. **Task 8** — 前端（类型、API、页面、路由、导航）
9. **Task 9** — Redis 配额同步 Quartz Job

**验证检查点：**
- 后端编译通过（`mvn clean install -DskipTests`）
- 令牌 CRUD 接口正常（Swagger 测试）
- Bearer Token 认证正常（curl 测试 `/api/open/upload`）
- 前端页面正常渲染，令牌列表/新建/编辑/删除功能正常
- 配额限制生效（超额返回 4014 错误码）
