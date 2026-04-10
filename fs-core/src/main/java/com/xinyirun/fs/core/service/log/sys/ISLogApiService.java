package com.xinyirun.fs.core.service.log.sys;

import com.xinyirun.fs.bean.entity.log.sys.SLogApiEntity;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zxh
 * @since 2019-07-04
 */
public interface ISLogApiService extends IBaseService<SLogApiEntity> {

    /**
     * 异步保存
     * @param entity
     */
    void asyncSave(SLogApiEntity entity);

}
