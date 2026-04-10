package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.xinyirun.fs.bean.entity.fs.SBackupLogEntity;
import com.xinyirun.fs.bean.entity.fs.SDiskfileEntity;
import com.xinyirun.fs.bean.entity.sys.app.SAppConfigEntity;
import com.xinyirun.fs.bean.entity.sys.config.config.SConfigEntity;
import com.xinyirun.fs.bean.vo.fs.SBackupLogVo;
import com.xinyirun.fs.bean.vo.fs.SDiskfileVo;
import com.xinyirun.fs.common.annotations.SysLogAnnotion;
import com.xinyirun.fs.common.constant.SystemConstant;
import com.xinyirun.fs.common.utils.LocalDateTimeUtils;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SBackupLogMapper;
import com.xinyirun.fs.core.mapper.fs.SDiskfileMapper;
import com.xinyirun.fs.core.service.fs.IBackupLogService;
import com.xinyirun.fs.core.service.fs.ISDiskfileService;
import com.xinyirun.fs.core.service.sys.app.token.ISTokenService;
import com.xinyirun.fs.core.service.sys.config.config.ISConfigService;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.Date;
import java.util.Map;

/**
 * <p>
 *  服务实现类
 * </p>
 *
 * @author htt
 * @since 2021-11-05
 */
@Service
@Slf4j
public class SBackupLogServiceImpl extends ServiceImpl<SBackupLogMapper, SBackupLogEntity> implements IBackupLogService {

    @Autowired
    private SBackupLogMapper mapper;

    @Override
    @Transactional(rollbackFor = Exception.class)
    public void insert(SBackupLogVo vo) {
        SBackupLogEntity entity = new SBackupLogEntity();
        BeanUtilsSupport.copyProperties(vo, entity);
        mapper.insert(entity);
    }
}
