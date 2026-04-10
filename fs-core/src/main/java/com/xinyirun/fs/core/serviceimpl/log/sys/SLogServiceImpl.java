package com.xinyirun.fs.core.serviceimpl.log.sys;

import com.xinyirun.fs.bean.entity.log.sys.SLogSysEntity;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.mapper.log.sys.SLogMapper;
import com.xinyirun.fs.core.service.log.sys.ISLogService;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author zxh
 * @since 2019-07-04
 */
@Service
public class SLogServiceImpl extends BaseServiceImpl<SLogMapper, SLogSysEntity> implements ISLogService {

    /**
     * 异步保存
     * @param entity
     */
    @Async("logExecutor")
    @Override
    public void asyncSave(SLogSysEntity entity) {
        super.save(entity);
    }

}
