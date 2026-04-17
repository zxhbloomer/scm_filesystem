package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.STokenEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.bean.vo.fs.STokenVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;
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

    /**
     * 对外上传时的令牌校验（含 Redis 缓存、配额原子递增）
     * 返回 null 表示令牌无效，抛出 ApiBusinessException 表示业务拒绝
     */
    STokenVo validateAndConsume(String secretKey, String clientIp);

    /**
     * 根据令牌策略选择存储配置（weight 加权随机 / failover 优先级）
     */
    SStorageSettingVo selectStorage(STokenVo token);

    /**
     * 将 Redis 中的配额计数同步回数据库（由 Quartz Job 调用）
     */
    void syncUsedQuota(String tokenId, int count);
}
