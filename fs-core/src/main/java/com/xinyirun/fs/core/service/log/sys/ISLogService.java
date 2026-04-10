package com.xinyirun.fs.core.service.log.sys;

import com.xinyirun.fs.bean.entity.log.sys.SLogSysEntity;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zxh
 * @since 2019-07-04
 */
public interface ISLogService extends IBaseService<SLogSysEntity> {

    /**
     * 异步保存
     * @param entity
     */
    void asyncSave(SLogSysEntity entity);

}
