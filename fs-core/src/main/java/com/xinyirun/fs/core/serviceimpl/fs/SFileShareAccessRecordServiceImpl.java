package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileShareAccessRecordEntity;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.vo.fs.SFileShareAccessRecordVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SFileShareAccessRecordMapper;
import com.xinyirun.fs.core.service.fs.ISFileShareAccessRecordService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SFileShareAccessRecordServiceImpl extends BaseServiceImpl<SFileShareAccessRecordMapper, SFileShareAccessRecordEntity>
        implements ISFileShareAccessRecordService {

    @Autowired
    private SFileShareAccessRecordMapper mapper;

    @Override
    public List<SFileShareAccessRecordVo> selectByShareId(String shareId) {
        return mapper.selectByShareId(shareId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SFileShareAccessRecordVo vo) {
        SFileShareAccessRecordEntity entity = (SFileShareAccessRecordEntity) BeanUtilsSupport.copyProperties(vo, SFileShareAccessRecordEntity.class);
        int rtn = mapper.insert(entity);
        return InsertResultUtil.OK(rtn);
    }
}
