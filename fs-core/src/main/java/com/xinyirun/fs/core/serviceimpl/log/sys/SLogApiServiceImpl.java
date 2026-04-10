package com.xinyirun.fs.core.serviceimpl.log.sys;

import com.xinyirun.fs.bean.entity.log.sys.SLogApiEntity;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.mapper.log.sys.SLogApiMapper;
import com.xinyirun.fs.core.service.log.sys.ISLogApiService;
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
public class SLogApiServiceImpl extends BaseServiceImpl<SLogApiMapper, SLogApiEntity> implements ISLogApiService {

    /**
     * 异步保存
     * @param entity
     */
    @Async("logExecutor")
    @Override
    public void asyncSave(SLogApiEntity entity) {
        super.save(entity);
    }

}
