package com.xinyirun.fs.core.serviceimpl.fs;

import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileFavoriteEntity;
import com.xinyirun.fs.bean.result.utils.v1.DeleteResultUtil;
import com.xinyirun.fs.bean.result.utils.v1.InsertResultUtil;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import com.xinyirun.fs.common.utils.bean.BeanUtilsSupport;
import com.xinyirun.fs.core.mapper.fs.SFileFavoriteMapper;
import com.xinyirun.fs.core.service.fs.ISFileFavoriteService;
import com.xinyirun.fs.core.serviceimpl.base.v1.BaseServiceImpl;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
public class SFileFavoriteServiceImpl extends BaseServiceImpl<SFileFavoriteMapper, SFileFavoriteEntity>
        implements ISFileFavoriteService {

    @Autowired
    private SFileFavoriteMapper mapper;

    @Override
    public List<SFileFavoriteVo> selectByUserId(String userId) {
        return mapper.selectByUserId(userId);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public InsertResultAo<Integer> insert(SFileFavoriteVo vo) {
        SFileFavoriteEntity entity = (SFileFavoriteEntity) BeanUtilsSupport.copyProperties(vo, SFileFavoriteEntity.class);
        int rtn = mapper.insert(entity);
        return InsertResultUtil.OK(rtn);
    }

    @Transactional(rollbackFor = Exception.class)
    @Override
    public DeleteResultAo<Integer> delete(String userId, String fileId) {
        // 联合主键：必须用专用 @Delete 方法，deleteById 只用 user_id 会删除整个用户收藏
        int result = mapper.deleteByUserAndFile(userId, fileId);
        return DeleteResultUtil.OK(result);
    }
}
