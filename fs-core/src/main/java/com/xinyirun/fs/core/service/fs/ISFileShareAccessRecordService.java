package com.xinyirun.fs.core.service.fs;

import com.xinyirun.fs.bean.ao.result.InsertResultAo;
import com.xinyirun.fs.bean.entity.fs.SFileShareAccessRecordEntity;
import com.xinyirun.fs.bean.vo.fs.SFileShareAccessRecordVo;
import com.xinyirun.fs.core.service.base.v1.IBaseService;

import java.util.List;

public interface ISFileShareAccessRecordService extends IBaseService<SFileShareAccessRecordEntity> {
    List<SFileShareAccessRecordVo> selectByShareId(String shareId);
    InsertResultAo<Integer> insert(SFileShareAccessRecordVo vo);
}
