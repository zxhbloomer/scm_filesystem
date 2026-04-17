package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.redis.core.Cursor;
import org.springframework.data.redis.core.ScanOptions;
import org.springframework.data.redis.core.StringRedisTemplate;
import org.springframework.stereotype.Service;

/**
 * 令牌配额 Redis → DB 同步 Job
 * <p>
 * Quartz 配置：class_name=tokenQuotaSyncJob, method_name=syncQuota
 * 建议 cron：0 0/5 * * * ?（每 5 分钟）
 */
@Slf4j
@Service("tokenQuotaSyncJob")
public class TokenQuotaSyncJob {

    private static final String TOKEN_QUOTA_PREFIX = "fs:token:quota:";

    @Autowired
    private StringRedisTemplate redisTemplate;

    @Autowired
    private ISTokenManageService tokenManageService;

    /**
     * 将 Redis 中的配额计数同步回数据库。
     * 使用 SCAN 游标迭代，避免 KEYS 命令阻塞 Redis。
     */
    public void syncQuota() {
        ScanOptions options = ScanOptions.scanOptions()
                .match(TOKEN_QUOTA_PREFIX + "*")
                .count(100)
                .build();

        int synced = 0;
        try (Cursor<String> cursor = redisTemplate.scan(options)) {
            while (cursor.hasNext()) {
                String key = cursor.next();
                String tokenId = key.substring(TOKEN_QUOTA_PREFIX.length());
                String val = redisTemplate.opsForValue().get(key);
                if (val == null) continue;
                try {
                    int count = Integer.parseInt(val);
                    tokenManageService.syncUsedQuota(tokenId, count);
                    synced++;
                } catch (NumberFormatException e) {
                    log.warn("TokenQuotaSyncJob: invalid quota value for key={}, val={}", key, val);
                } catch (Exception e) {
                    log.error("TokenQuotaSyncJob: failed to sync quota for tokenId={}", tokenId, e);
                }
            }
        } catch (Exception e) {
            log.error("TokenQuotaSyncJob: scan failed", e);
        }
        log.info("TokenQuotaSyncJob: synced {} token quota(s) to DB", synced);
    }
}
