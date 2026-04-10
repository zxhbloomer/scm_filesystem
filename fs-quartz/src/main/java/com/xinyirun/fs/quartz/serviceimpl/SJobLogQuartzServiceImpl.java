package com.xinyirun.fs.quartz.serviceimpl;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinyirun.fs.bean.entity.quartz.SJobLogEntity;
import com.xinyirun.fs.quartz.mapper.SJobLogQuartzMapper;
import com.xinyirun.fs.quartz.service.ISJobLogQuartzService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author jobob
 * @since 2019-07-04
 */
@Service
public class SJobLogQuartzServiceImpl extends ServiceImpl<SJobLogQuartzMapper, SJobLogEntity> implements ISJobLogQuartzService {

    @Autowired
    private SJobLogQuartzMapper mapper;

    /**
     * 新增任务日志
     *
     * @param jobLog 调度日志信息
     */
    @Override
    public void addJobLog(SJobLogEntity jobLog)
    {
        mapper.insert(jobLog);
    }
}
