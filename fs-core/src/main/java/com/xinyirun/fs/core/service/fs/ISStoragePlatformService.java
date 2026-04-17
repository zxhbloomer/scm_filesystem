package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.entity.fs.SStoragePlatformEntity;
import com.xinyirun.fs.bean.vo.fs.SStoragePlatformVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

public interface ISStoragePlatformService extends IBaseService<SStoragePlatformEntity> {
    List<SStoragePlatformVo> selectAll();
    SStoragePlatformVo selectByIdentifier(String identifier);
}
