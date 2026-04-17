package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SUserTransferSettingEntity;
import com.xinyirun.fs.bean.vo.fs.SUserTransferSettingVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

public interface ISUserTransferSettingService extends IBaseService<SUserTransferSettingEntity> {
    SUserTransferSettingVo selectByUserId(String userId);
    InsertResultAo<Integer> insert(SUserTransferSettingVo vo);
    UpdateResultAo<Integer> update(SUserTransferSettingVo vo);
}
