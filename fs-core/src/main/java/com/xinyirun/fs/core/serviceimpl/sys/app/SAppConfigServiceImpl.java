package com.xinyirun.fs.core.serviceimpl.sys.app;

import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.vo.sys.config.config.SAppConfigVo;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.mapper.sys.app.SAppConfigMapper;
import com.xinyirun.fs.core.service.sys.app.ISAppConfigService;
import org.springframework.cache.annotation.Cacheable;
import org.springframework.stereotype.Service;

/**
 * <p>
 * app配置表 服务实现类
 * </p>
 *
 * @author htt
 * @since 2021-09-23
 */
@Service
public class SAppConfigServiceImpl extends BaseServiceImpl<SAppConfigMapper, SAppConfigEntity> implements ISAppConfigService {

}
