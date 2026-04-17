package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.ao.result.DeleteResultAo;
import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileFavoriteEntity;
import com.xinyirun.fs.bean.vo.fs.SFileFavoriteVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

public interface ISFileFavoriteService extends IBaseService<SFileFavoriteEntity> {
    List<SFileFavoriteVo> selectByUserId(String userId);
    InsertResultAo<Integer> insert(SFileFavoriteVo vo);
    DeleteResultAo<Integer> delete(String userId, String fileId);
}
