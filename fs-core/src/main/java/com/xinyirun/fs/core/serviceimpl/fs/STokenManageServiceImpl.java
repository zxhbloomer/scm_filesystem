package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.entity.fs.STokenStorageEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.common.enums.ApiResultEnum;
import com.xinyirun.fs.common.exception.api.ApiBusinessException;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.STokenMapper;
import com.xinyirun.fs.core.mapper.fs.STokenStorageMapper;
import com.xinyirun.fs.bean.vo.common.condition.PageCondition;
import com.xinyirun.fs.core.service.fs.ISStorageSettingService;
import com.xinyirun.fs.core.service.fs.ISTokenManageService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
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
public class STokenManageServiceImpl extends BaseServiceImpl<STokenMapper, STokenEntity>
        implements ISTokenManageService {

    @Autowired private STokenMapper mapper;
    @Autowired private STokenStorageMapper tokenStorageMapper;
    @Autowired private StringRedisTemplate redisTemplate;
    @Autowired private ISStorageSettingService storageSettingService;
    @Autowired private ObjectMapper objectMapper;

    private static final String TOKEN_META_PREFIX = "fs:token:meta:";
    private static final String TOKEN_QUOTA_PREFIX = "fs:token:quota:";
    private static final long TOKEN_META_TTL = 5 * 60L;

    @Override
    public IPage<STokenVo> selectPage(STokenVo searchCondition) {
        PageCondition pc = searchCondition.getPageCondition();
        long current = (pc != null && pc.getCurrent() > 0) ? pc.getCurrent() : 1;
        long size = (pc != null && pc.getSize() > 0) ? pc.getSize() : 20;
        Page<STokenVo> page = new Page<>(current, size);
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
        entity.setDeleted(false);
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
        return InsertResultUtil.OK(result);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> update(STokenVo vo) {
        STokenEntity entity = mapper.selectById(vo.getId());
        if (entity == null) throw new ApiBusinessException(ApiResultEnum.TOKEN_INVALID);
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
        return UpdateResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public DeleteResultAo<Integer> deleteById_(String id) {
        STokenEntity entity = mapper.selectById(id);
        if (entity == null) throw new ApiBusinessException(ApiResultEnum.TOKEN_INVALID);
        redisTemplate.delete(TOKEN_META_PREFIX + entity.getSecret_key());
        redisTemplate.delete(TOKEN_QUOTA_PREFIX + entity.getId());
        entity.setDeleted(true);
        mapper.updateById(entity);
        tokenStorageMapper.deleteByTokenId(id);
        return DeleteResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<Integer> toggleStatus(String id, Integer status) {
        STokenEntity entity = mapper.selectById(id);
        if (entity == null) throw new ApiBusinessException(ApiResultEnum.TOKEN_INVALID);
        entity.setStatus(status);
        mapper.updateById(entity);
        redisTemplate.delete(TOKEN_META_PREFIX + entity.getSecret_key());
        return UpdateResultUtil.OK(1);
    }

    @Override
    @Transactional(rollbackFor = Exception.class)
    public UpdateResultAo<String> resetSecretKey(String id) {
        STokenEntity entity = mapper.selectById(id);
        if (entity == null) throw new ApiBusinessException(ApiResultEnum.TOKEN_INVALID);
        String oldKey = entity.getSecret_key();
        String newKey = generateSecretKey();
        redisTemplate.delete(TOKEN_META_PREFIX + oldKey);
        redisTemplate.delete(TOKEN_QUOTA_PREFIX + entity.getId());
        entity.setSecret_key(newKey);
        mapper.updateById(entity);
        return UpdateResultUtil.OK(newKey);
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
            throw new ApiBusinessException(ApiResultEnum.TOKEN_EXPIRED);
        }

        if (token.getAllow_ips() != null && !token.getAllow_ips().isBlank()) {
            boolean allowed = Arrays.stream(token.getAllow_ips().split("[\\r\\n]+"))
                .map(String::trim).filter(s -> !s.isEmpty()).anyMatch(ip -> ip.equals(clientIp));
            if (!allowed) throw new ApiBusinessException(ApiResultEnum.TOKEN_IP_FORBIDDEN);
        }

        if (token.getQuota() != null && token.getQuota() > 0) {
            String quotaKey = TOKEN_QUOTA_PREFIX + token.getId();
            String lua = "local cur = redis.call('INCR', KEYS[1])\n"
                + "if tonumber(ARGV[1]) > 0 and cur > tonumber(ARGV[1]) then\n"
                + "  redis.call('DECR', KEYS[1])\n  return -1\nend\nreturn cur";
            DefaultRedisScript<Long> script = new DefaultRedisScript<>(lua, Long.class);
            Long r = redisTemplate.execute(script,
                Collections.singletonList(quotaKey), String.valueOf(token.getQuota()));
            if (r != null && r == -1L) throw new ApiBusinessException(ApiResultEnum.TOKEN_QUOTA_EXCEEDED);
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

    @Override
    public void syncUsedQuota(String tokenId, int count) {
        STokenEntity entity = mapper.selectById(tokenId);
        if (entity == null) return;
        entity.setUsed_quota(count);
        mapper.updateById(entity);
    }
}
