package com.xinyirun.fs.core.service.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SStorageSettingEntity;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

public interface ISStorageSettingService extends IBaseService<SStorageSettingEntity> {
    IPage<SStorageSettingVo> selectPage(SStorageSettingVo searchCondition);
    List<SStorageSettingVo> selectByUserId(String userId);
    SStorageSettingVo selectById_(String id);
    List<SStorageSettingVo> selectEnabledByUserId(String userId);
    InsertResultAo<Integer> insert(SStorageSettingVo vo);
    UpdateResultAo<Integer> update(SStorageSettingVo vo);
    UpdateResultAo<Integer> toggleEnabled(String id, Boolean enabled);
    DeleteResultAo<Integer> deleteById_(String id);
}
