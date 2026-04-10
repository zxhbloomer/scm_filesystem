package com.xinyirun.fs.core.service.log.operate;

import com.xinyirun.fs.bean.bo.log.operate.CustomOperateBo;
import com.xinyirun.fs.bean.entity.log.operate.SLogOperEntity;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

/**
 * <p>
 *  服务类
 * </p>
 *
 * @author zxh
 * @since 2019-07-04
 */
public interface ISLogOperService extends IBaseService<SLogOperEntity> {

    /**
     * 插入一条记录
     * @return
     */
    InsertResultAo<Boolean> save(CustomOperateBo cobo) ;
}
