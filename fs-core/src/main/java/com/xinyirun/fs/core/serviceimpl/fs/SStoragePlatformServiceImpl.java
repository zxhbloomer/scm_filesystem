package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.bean.entity.fs.SStoragePlatformEntity;
import com.xinyirun.fs.bean.vo.fs.SStoragePlatformVo;
import com.xinyirun.fs.core.mapper.fs.SStoragePlatformMapper;
import com.xinyirun.fs.core.service.fs.ISStoragePlatformService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.List;

@Service
public class SStoragePlatformServiceImpl extends BaseServiceImpl<SStoragePlatformMapper, SStoragePlatformEntity>
        implements ISStoragePlatformService {

    @Autowired
    private SStoragePlatformMapper mapper;

    @Override
    public List<SStoragePlatformVo> selectAll() {
        return mapper.selectAll();
    }

    @Override
    public SStoragePlatformVo selectByIdentifier(String identifier) {
        return mapper.selectByIdentifier(identifier);
    }
}
