package com.xinyirun.fs.core.serviceimpl.fs;

import com.baomidou.mybatisplus.core.metadata.IPage;
import com.baomidou.mybatisplus.extension.plugins.pagination.Page;
import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.ao.result.UpdateResultAo;
import com.xinyirun.fs.bean.entity.fs.SStorageSettingEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.UpdateResultUtil;
import com.xinyirun.fs.bean.vo.fs.SStorageSettingVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SStorageSettingMapper;
import com.xinyirun.fs.core.service.fs.ISStorageSettingService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import com.xinyirun.fs.core.utils.mybatis.PageUtil;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.UUID;

@Service
public class SStorageSettingServiceImpl extends BaseServiceImpl<SStorageSettingMapper, SStorageSettingEntity>
        implements ISStorageSettingService {

    @Autowired
    private SStorageSettingMapper mapper;

    @Override
    public IPage<SStorageSettingVo> selectPage(SStorageSettingVo searchCondition) {
        Page<SStorageSettingEntity> pageCondition = new Page<>(
                searchCondition.getPageCondition().getCurrent(),
                searchCondition.getPageCondition().getSize());
        PageUtil.setSort(pageCondition, searchCondition.getPageCondition().getSort());
        return mapper.selectPage(pageCondition, searchCondition);
    }

    @Override
    public List<SStorageSettingVo> selectByUserId(String userId) {
        return mapper.selectByUserId(userId);
    }

    @Override
    public SStorageSettingVo selectById_(String id) {
        return mapper.selectById_(id);
    }

    @Override
    public List<SStorageSettingVo> selectEnabledByUserId(String userId) {
        return mapper.selectEnabledByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SStorageSettingVo vo) {
        SStorageSettingEntity entity = (SStorageSettingEntity) BeanUtilsSupport.copyProperties(vo, SStorageSettingEntity.class);
        entity.setId(UUID.randomUUID().toString().replace("-", ""));
        entity.setDeleted(false);
        entity.setEnabled(false);
        int rtn = mapper.insert(entity);
        return InsertResultUtil.OK(rtn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UpdateResultAo<Integer> update(SStorageSettingVo vo) {
        SStorageSettingEntity entity = mapper.selectById(vo.getId());
        entity.setPlatform_identifier(vo.getPlatform_identifier());
        entity.setConfig_data(vo.getConfig_data());
        entity.setRemark(vo.getRemark());
        return UpdateResultUtil.OK(mapper.updateById(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public UpdateResultAo<Integer> toggleEnabled(String id, Boolean enabled) {
        SStorageSettingEntity entity = mapper.selectById(id);
        entity.setEnabled(enabled);
        return UpdateResultUtil.OK(mapper.updateById(entity));
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> deleteById_(String id) {
        // 逻辑删除：设置 deleted=1，@TableLogic 会自动处理
        int result = mapper.deleteById(id);
        return DeleteResultUtil.OK(result);
    }
}
