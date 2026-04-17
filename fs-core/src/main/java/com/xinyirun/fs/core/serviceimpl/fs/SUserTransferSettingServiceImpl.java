package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SUserTransferSettingEntity;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.fs.SUserTransferSettingVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SUserTransferSettingMapper;
import com.xinyirun.fs.core.service.fs.ISUserTransferSettingService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

@Service
public class SUserTransferSettingServiceImpl extends BaseServiceImpl<SUserTransferSettingMapper, SUserTransferSettingEntity>
        implements ISUserTransferSettingService {

    @Autowired
    private SUserTransferSettingMapper mapper;

    @Override
    public SUserTransferSettingVo selectByUserId(String userId) {
        return mapper.selectByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SUserTransferSettingVo vo) {
        SUserTransferSettingEntity entity = (SUserTransferSettingEntity) BeanUtilsSupport.copyProperties(vo, SUserTransferSettingEntity.class);
        int rtn = mapper.insert(entity);
        vo.setId(entity.getId());
        return InsertResultUtil.OK(rtn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UpdateResultAo<Integer> update(SUserTransferSettingVo vo) {
        vo.setC_time(null);
        SUserTransferSettingEntity entity = (SUserTransferSettingEntity) BeanUtilsSupport.copyProperties(vo, SUserTransferSettingEntity.class);
        return UpdateResultUtil.OK(mapper.updateById(entity));
    }
}
